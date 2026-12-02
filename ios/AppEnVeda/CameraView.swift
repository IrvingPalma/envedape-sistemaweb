import SwiftUI
import AVFoundation
import PhotosUI

// MARK: - Modelo de Embarcación
struct Embarcacion: Decodable, Identifiable {
    let id: UUID = UUID()
    let idEmbarcacion: Int64
    let nombre: String
    let matricula: String
    let urlFoto: String
}

// MARK: - CameraModel
final class CameraModel: NSObject, ObservableObject {
    let session = AVCaptureSession()
    private let photoOutput = AVCapturePhotoOutput()
    private var completion: ((UIImage?) -> Void)?
    
    override init() {
        super.init()
        configureSession()
    }
    
    private func configureSession() {
        session.beginConfiguration()
        guard let device = AVCaptureDevice.default(for: .video),
              let input = try? AVCaptureDeviceInput(device: device),
              session.canAddInput(input),
              session.canAddOutput(photoOutput)
        else {
            session.commitConfiguration()
            return
        }
        session.addInput(input)
        session.addOutput(photoOutput)
        session.commitConfiguration()
    }
    
    func startSession() { session.startRunning() }
    func stopSession()  { session.stopRunning() }
    
    func capturePhoto(completion: @escaping (UIImage?) -> Void) {
        self.completion = completion
        let settings = AVCapturePhotoSettings()
        photoOutput.capturePhoto(with: settings, delegate: self)
    }
}

extension CameraModel: AVCapturePhotoCaptureDelegate {
    func photoOutput(_ output: AVCapturePhotoOutput,
                     didFinishProcessingPhoto photo: AVCapturePhoto,
                     error: Error?) {
        if let error = error {
            print("Error al capturar la foto: \(error.localizedDescription)")
            completion?(nil)
            return
        }
        guard let data = photo.fileDataRepresentation(),
              let image = UIImage(data: data)
        else {
            completion?(nil)
            return
        }
        completion?(image)
    }
}

// MARK: - CameraPreview
struct CameraPreview: UIViewRepresentable {
    @ObservedObject var cameraModel: CameraModel
    
    func makeUIView(context: Context) -> UIView {
        let view = UIView()
        let layer = AVCaptureVideoPreviewLayer(session: cameraModel.session)
        layer.videoGravity = .resizeAspectFill
        view.layer.addSublayer(layer)
        context.coordinator.layer = layer
        return view
    }
    
    func updateUIView(_ uiView: UIView, context: Context) {
        DispatchQueue.main.async {
            context.coordinator.layer?.frame = uiView.bounds
        }
    }
    
    func makeCoordinator() -> Coordinator { Coordinator() }
    class Coordinator { var layer: AVCaptureVideoPreviewLayer? }
}

// MARK: - PhotoPicker
struct PhotoPicker: UIViewControllerRepresentable {
    @Binding var images: [UIImage]
    let maxSelection: Int
    
    func makeUIViewController(context: Context) -> PHPickerViewController {
        var config = PHPickerConfiguration()
        config.selectionLimit = maxSelection - images.count
        config.filter = .images
        
        let picker = PHPickerViewController(configuration: config)
        picker.delegate = context.coordinator
        return picker
    }
    func updateUIViewController(_ uiViewController: PHPickerViewController, context: Context) {}
    func makeCoordinator() -> Coordinator { Coordinator(self) }
    
    class Coordinator: NSObject, PHPickerViewControllerDelegate {
        let parent: PhotoPicker
        init(_ parent: PhotoPicker) { self.parent = parent }
        
        func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
            picker.dismiss(animated: true)
            for result in results {
                if result.itemProvider.canLoadObject(ofClass: UIImage.self) {
                    result.itemProvider.loadObject(ofClass: UIImage.self) { (object, _) in
                        guard let image = object as? UIImage else { return }
                        DispatchQueue.main.async {
                            self.parent.images.append(image)
                        }
                    }
                }
            }
        }
    }
}

// MARK: - CameraView principal
struct CameraView: View {
    @EnvironmentObject var appViewModel: AppViewModel
    
    @StateObject private var cameraModel = CameraModel()
    @State private var capturedImages: [UIImage] = []
    @State private var showPhotoPicker = false
    @Binding var selectedTab: Int
    // IDs y campos
    @State private var inspeccionId: Int64 = 0
    @State private var pescaId: Int64 = 0
    
    // Estados para mostrar/ocultar modales personalizados
    @State private var showInitialModal = true           // Por ejemplo: "¿Deseas iniciar inspección?"
    @State private var showAnotherPescaModal = false       // "¿Inspeccionar otra pesca?"
    @State private var showResultModal = false             // Resultado de /pescas/subir
    @State private var showEmbarcacionesModal = false      // Modal con lista de embarcaciones
    @State private var showUbicacionPesoModal = false        // Modal para Ubicación/Peso al iniciar inspección
    @State private var showPesoModal = false               // Modal para el peso (nueva pesca)
    
    @State private var showPreview = false
    @State private var selectedPreviewImage: UIImage?
    
    @State private var result = false
    @State private var species = ""
    @State private var count = 0
    @State private var fotoUrl = ""
    
    // Embarcaciones
    @State private var embarcaciones: [Embarcacion] = []
    @State private var selectedEmbarcacionId: Int64 = 0
    
    // Datos de ubicación y peso
    @State private var ubicacion: String = ""
    @State private var peso: String = ""
    private func resetState() {
        showInitialModal      = true
        showAnotherPescaModal = false
        showResultModal       = false
        showEmbarcacionesModal = false
        showUbicacionPesoModal = false
        showPesoModal         = false
        capturedImages.removeAll()
        // …cualquier otra variable que quieras limpiar
    }
    @State private var isUploading = false
    var body: some View {
        ZStack {
            // ---------- VISOR A PANTALLA COMPLETA ----------
            CameraPreview(cameraModel: cameraModel)
               // .ignoresSafeArea(.horizontal)                          // llega a los bordes
                .onAppear { cameraModel.startSession() }
                .onDisappear { cameraModel.stopSession() }
            
            // ---------- CONTROLES SUPERPUESTOS ------------
            VStack {
                Spacer()
                
                // Carrusel (solo si hay fotos)
                if !capturedImages.isEmpty {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(Array(capturedImages.enumerated()), id:\.offset) { (i,img) in
                                ZStack(alignment: .topTrailing) {
                                    
                                    
                                    ZStack {
                                        // Un fondo transparente, para "reservar" el tamaño
                                        Color.clear
                                        
                                        // Imagen en miniatura
                                        Image(uiImage: img)
                                            .resizable()
                                            .scaledToFill()
                                            .frame(width: 70, height: 70)
                                            .clipShape(RoundedRectangle(cornerRadius: 8))
                                    }
                                    // Ajuste del frame para dar espacio a la equis
                                    .frame(width: 90, height: 90)
                                    .contentShape(Rectangle()) // Para que onTapGesture funcione en todo el rectángulo
                                    .onTapGesture {
                                        // 2) Mostrar vista previa en grande
                                        print("Imagen tocada para vista previa")
                                        selectedPreviewImage = img
                                        print("Seleccionada imagen: \(img)")
//                                        showPreview = true
                                    }
                                    
                                    
                                    Button {
                                        capturedImages.remove(at: i)
                                    } label: {
                                        Image(systemName: "xmark.circle.fill")
                                            .resizable()                       // para poder fijar tamaño exacto
                                            .frame(width: 22, height: 22)      // un poco más grande
                                            .foregroundColor(.white)           // icono blanco
                                            .background(Color.black.opacity(0.6)) // disco semitransparente detrás
                                            .clipShape(Circle())
                                    }
                                    .offset(x: 3, y: 1)
                                }
                            }
                        }
                        .padding(.horizontal, 16)
                    }
                    .padding(.bottom, 6)
                    .transition(.move(edge: .bottom))
                }
                
                // Barra inferior estilo cámara iOS
                HStack(spacing: 40) {
                    // Galería (última miniatura o icono)
                    Button {
                        showPhotoPicker = true
                    } label: {
                        Image(systemName: "photo.on.rectangle")
                            .font(.system(size: 32))
                            .foregroundColor(.white)
                    }
                    
                    // Botón disparo
                    Button {
                        if capturedImages.count < 5 {
                            cameraModel.capturePhoto { img in
                                if let img { capturedImages.append(img) }
                            }
                        }
                    } label: {
                        Circle()
                            .fill(Color.white)
                            .frame(width: 80, height: 80)
                            .overlay(Circle().stroke(Color.white, lineWidth: 4))
                    }
                    
                    // Contador
                    Text("\(capturedImages.count)/5")
                        .font(.headline)
                        .foregroundColor(.white.opacity(0.8))
                }
                .padding(.vertical, 18)
                .frame(maxWidth: .infinity)
                .background(
                    LinearGradient(colors: [.black.opacity(0.85), .black.opacity(0.3), .clear],
                                   startPoint: .bottom, endPoint: .top)
                )
                
                // Botón ENVIAR
                .safeAreaInset(edge: .bottom) {      // ⬅️ nuevo contenedor
                    Button {
                        guard !capturedImages.isEmpty else { return }
                        isUploading = true
                        submitPhotos()
                    } label: {
                        Text("Enviar fotos")
                            .fontWeight(.semibold)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(Color.white)
                            .foregroundColor(.black)
                            .clipShape(Capsule())
                            .padding(.horizontal, 32)
                    }
                    .padding(.bottom, 15)              // pequeño margen sobre el TabView
                }
            }
            .ignoresSafeArea(.keyboard)   // por si abres el picker
            
            // ---------- OVERLAY DE CARGA ----------
            if isUploading {
                Color.black.opacity(0.4).ignoresSafeArea()
                ProgressView("Subiendo…")
                    .padding(24)
                    .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: 12))
            }
            Group {
                // Ejemplo: Modal para Embarcaciones (antes sheet)
                if showEmbarcacionesModal {
                    CustomModal(isPresented: $showEmbarcacionesModal) {
                        EmbarcacionesSheet(embarcaciones: embarcaciones,
                                           onSelect: { emb in
                            self.selectedEmbarcacionId = emb.idEmbarcacion
                        },
                                           onAccept: {
                            // Una vez elegida la embarcación, se cierra este modal y se abre el siguiente
                            showEmbarcacionesModal = false
                            showUbicacionPesoModal = true
                        })
                        .frame(maxWidth: .infinity, maxHeight: 400)
                    }
                }
                
                // Ejemplo: Modal para Ubicación y Peso (antes sheet)
                if showUbicacionPesoModal {
                    CustomModal(isPresented: $showUbicacionPesoModal) {
                        UbicacionPesoSheet(ubicacion: $ubicacion, peso: $peso, onAccept: {
                            // Llamada real a registrar inspección
                            registrarInspeccion()
                            showUbicacionPesoModal = false
                        }, onCancel: {
                            cameraModel.startSession()
                            showUbicacionPesoModal = false
                        })
                        .frame(maxWidth: .infinity, maxHeight: 300)
                    }
                }
                
                // Puedes anidar otros modales (por ejemplo, el modal para el peso de una nueva pesca o los resultados)
                // de manera similar:
                
                if showPesoModal {
                    CustomModal(isPresented: $showPesoModal) {
                        PesoSheet(peso: $peso, onAccept: {
                            registrarNuevaPesca()
                            showPesoModal = false
                        }, onCancel: {
                            cameraModel.startSession()
                            showPesoModal = false
                        })
                        .frame(maxWidth: .infinity, maxHeight: 300)
                    }
                }
                
                // Para simular los alerts personalizados, puedes crear modales con el contenido de alerta.
                if showResultModal {
                    CustomModal(isPresented: $showResultModal) {
                        ResultModalView(
                            isAlert: result,
                            species: species,
                            count: count,
                            fotoUrl: fotoUrl,
                            onAccept: {
                                withAnimation {
                                    showResultModal = false
                                    showAnotherPescaModal = true
                                }
                            }
                        )
                    }
                    // .frame(maxWidth: 300)
                }
                
                if showAnotherPescaModal {
                    CustomModal(isPresented: $showAnotherPescaModal) {
                        AnotherPescaModalView(
                            onYes: {
                                showAnotherPescaModal = false
                                showPesoModal = true
                            },
                            onNo: {
                                showAnotherPescaModal = false
                                showInitialModal = true
                            }
                        )
                    }
                    // .frame(maxWidth: 300)
                }
                
                if showInitialModal {
                    CustomModal(isPresented: $showInitialModal) {
                        ConfirmDialogView(
                            title: "¿Deseas iniciar inspección?",
                            onConfirm: {
                                showInitialModal = false
                                fetchEmbarcaciones()
                            },
                            onCancel: {
                                showInitialModal = false
                                selectedTab = 0
                                // Ir al home o cerrar vista
                            }
                        )
                    }
                    //.frame(maxWidth: 300)
                }
            }
        }
        .onChange(of: selectedTab) { newValue in
            if newValue == 2 {          // 2 = pestaña “Camera”
                resetState()
            }
        }
        //.ignoresSafeArea()
        
        .sheet(isPresented: $showPhotoPicker) {
            PhotoPicker(images: $capturedImages, maxSelection: 5)
        }
        .fullScreenCover(item: $selectedPreviewImage) { image in
            ImagePreviewView(image: image) {
                selectedPreviewImage = nil
            }
        }
    }
    
    // MARK: - submitPhotos (equivalente a pescas/subir en Android)
    func submitPhotos() {
        let token = appViewModel.token
        guard let url = URL(string: "\(ApiConfig.baseUrl)/pescas/subir") else { return }
        
        let boundary = "Boundary-\(UUID().uuidString)"
        var request = URLRequest(url: url)
        // El detector puede tardar en encender
        request.timeoutInterval = 240
        request.httpMethod = "POST"
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        request.setValue("multipart/form-data; boundary=\(boundary)", forHTTPHeaderField: "Content-Type")
        
        var body = Data()
        // pescaId
        body.append("--\(boundary)\r\n")
        body.append("Content-Disposition: form-data; name=\"pescaId\"\r\n\r\n")
        body.append("\(pescaId)\r\n")
        
        // inspeccionId
        body.append("--\(boundary)\r\n")
        body.append("Content-Disposition: form-data; name=\"inspeccionId\"\r\n\r\n")
        body.append("\(inspeccionId)\r\n")
        
        // Archivos (fotos)
        for (i, img) in capturedImages.enumerated() {
            if let imageData = img.jpegData(compressionQuality: 0.9) {
                body.append("--\(boundary)\r\n")
                body.append("Content-Disposition: form-data; name=\"files\"; filename=\"file\(i).jpg\"\r\n")
                body.append("Content-Type: image/jpeg\r\n\r\n")
                body.append(imageData)
                body.append("\r\n")
            }
        }
        
        body.append("--\(boundary)--\r\n")
        request.httpBody = body
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let error = error {
                print("Error al enviar: \(error)")
                return
            }
            guard let data = data else {
                print("Sin datos del servidor")
                return
            }
            do {
                if let json = try JSONSerialization.jsonObject(with: data, options: []) as? [String:Any] {
                    self.result = json["result"] as? Bool ?? false
                    self.species = json["species"] as? String ?? ""
                    self.count = json["count"] as? Int ?? 0
                    self.fotoUrl = json["foto_url"] as? String ?? ""
                    
                    // Limpiar fotos
                    self.capturedImages.removeAll()
                    
                    // Mostrar resultado (alert)
                    DispatchQueue.main.async {
                        self.showResultModal = true
                    }
                }
            } catch {
                print("Error parseando JSON: \(error)")
            }
        }.resume()
    }
    
    // MARK: - registrarNuevaPesca (equivalente a /pescas en Android)
    func registrarNuevaPesca() {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/pescas") else { return }
        let token = appViewModel.token
        
        // Ejemplo de JSON igual que en Android:
        // {
        //   "inspeccionId": {inspeccionId},
        //   "peso": {peso (Double)},
        //   "veda": null,
        //   "activo": 1
        // }
        
        let pescaDouble = Double(peso) ?? 0.0
        let json: [String: Any] = [
            "inspeccionId": inspeccionId,
            "peso": pescaDouble,
            "veda": NSNull(),
            "activo": 1
        ]
        
        guard let body = try? JSONSerialization.data(withJSONObject: json) else { return }
        
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.addValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        req.addValue("application/json; charset=utf-8", forHTTPHeaderField: "Content-Type")
        req.httpBody = body
        
        URLSession.shared.dataTask(with: req) { data, response, error in
            if let error = error {
                print("Error al crear nueva pesca: \(error)")
                return
            }
            guard let data = data else { return }
            do {
                if let jsonResp = try JSONSerialization.jsonObject(with: data, options: []) as? [String:Any],
                   let newPescaId = jsonResp["id"] as? Int64 {
                    DispatchQueue.main.async {
                        self.pescaId = newPescaId
                        self.peso = ""  // limpiar campo
                        self.cameraModel.startSession()
                        print("Nueva pesca registrada con id: \(newPescaId)")
                    }
                }
            } catch {
                print("Error parseando JSON al crear nueva pesca: \(error)")
            }
        }.resume()
    }
    
    // MARK: - fetchEmbarcaciones (equivalente a /embarcaciones/informacion/inspector/{inspectorId})
    func fetchEmbarcaciones() {
        guard let inspectorId = appViewModel.inspectorId else {
            print("No inspectorId en appViewModel")
            return
        }
        let token = appViewModel.token
        
        let urlString = "\(ApiConfig.baseUrl)/embarcaciones/informacion/inspector/\(inspectorId)"
        guard let url = URL(string: urlString) else { return }
        
        var req = URLRequest(url: url)
        req.addValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: req) { data, response, error in
            if let error = error {
                print("Error en fetchEmbarcaciones:", error)
                return
            }
            guard let data = data else {
                print("No data")
                return
            }
            let debugString = String(data: data, encoding: .utf8) ?? ""
            print("DEBUG fetchEmbarcaciones =>", debugString)
            
            do {
                let dec = try JSONDecoder().decode([Embarcacion].self, from: data)
                DispatchQueue.main.async {
                    self.embarcaciones = dec
                    self.showEmbarcacionesModal = true
                    self.cameraModel.stopSession()
                }
            } catch {
                print("Error decodificando Embarcaciones:", error)
            }
        }.resume()
    }
    
    // MARK: - registrarInspeccion (equivalente a /inspecciones/registrar)
    func registrarInspeccion() {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/inspecciones/registrar") else { return }
        let token = appViewModel.token
        
        // Ejemplo JSON esperado:
        // {
        //   "idEmbarcacion": {selectedEmbarcacionId},
        //   "idInspector": {inspectorId},
        //   "ubicacion": "...",
        //   "pesoPesca": {Double}
        // }
        
        guard let inspectorId = appViewModel.inspectorId else {
            print("No inspectorId en appViewModel")
            return
        }
        
        let pescaDouble = Double(peso) ?? 0.0
        let json: [String: Any] = [
            "idEmbarcacion": selectedEmbarcacionId,
            "idInspector": inspectorId,
            "ubicacion": ubicacion,
            "pesoPesca": pescaDouble
        ]
        
        guard let body = try? JSONSerialization.data(withJSONObject: json) else { return }
        
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.addValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        req.addValue("application/json; charset=utf-8", forHTTPHeaderField: "Content-Type")
        req.httpBody = body
        
        URLSession.shared.dataTask(with: req) { data, response, error in
            if let error = error {
                print("Error en registrarInspeccion: \(error)")
                return
            }
            guard let data = data else { return }
            do {
                if let jsonResp = try JSONSerialization.jsonObject(with: data, options: []) as? [String:Any],
                   let idInspeccion = jsonResp["idInspeccion"] as? Int64,
                   let idPesca = jsonResp["idPesca"] as? Int64 {
                    
                    DispatchQueue.main.async {
                        self.inspeccionId = idInspeccion
                        self.pescaId = idPesca
                        
                        // Limpiar campos y reiniciar cámara
                        self.ubicacion = ""
                        self.peso = ""
                        self.cameraModel.startSession()
                        
                        print("Inspección creada id=\(idInspeccion), pescaId=\(idPesca)")
                    }
                }
            } catch {
                print("Error parseando JSON al registrar inspección: \(error)")
            }
        }.resume()
    }
}
struct ImagePreviewWrapper: View {
    let image: UIImage?
    let onClose: () -> Void
    
    var body: some View {
        Group {
            if let img = image {
                ImagePreviewView(image: img, onClose: onClose)
            } else {
                Color.black.ignoresSafeArea() // fondo mientras carga o si es nil
            }
        }
    }
}
struct ImagePreviewView: View {
    let image: UIImage
    let onClose: () -> Void
    
    var body: some View {
        ZStack(alignment: .topTrailing) {
            // Fondo negro
            Color.black.ignoresSafeArea()
            
            // Imagen centrada y escalada a "Fit"
            VStack {
                Spacer()
                Image(uiImage: image)
                    .resizable()
                    .scaledToFit()
                    .padding(.horizontal)
                Spacer()
            }
            
            // Botón para cerrar la vista previa
            Button(action: onClose) {
                Image(systemName: "xmark.circle.fill")
                    .resizable()
                    .frame(width: 30, height: 30)
                    .foregroundColor(.white)
                    .padding()
            }
        }
    }
}
// MARK: - EmbarcacionesSheet
struct EmbarcacionesSheet: View {
    let embarcaciones: [Embarcacion]
    let onSelect: (Embarcacion) -> Void
    let onAccept: () -> Void
    
    @State private var selectedEmbarcacionId: Int64 = 0
    
    var body: some View {
        NavigationView {
            VStack {
                // Títulos superiores
                Text("Selecciona embarcación")
                    .font(.title3)
                    .fontWeight(.semibold)
                    .padding(.top, 16)
                
                Text("Elige una embarcación de la lista.")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                    .padding(.bottom, 8)
                
                // Lista de embarcaciones
                List(embarcaciones) { emb in
                    Button {
                        selectedEmbarcacionId = emb.idEmbarcacion
                        onSelect(emb)
                    } label: {
                    
                            HStack(spacing: 12) {
                                // Imagen remota usando AsyncImage
                                AsyncImage(url: URL(string: emb.urlFoto)) { phase in
                                    switch phase {
                                    case .empty:
                                        ProgressView()
                                            .frame(width: 48, height: 48)
                                    case .success(let image):
                                        image
                                            .resizable()
                                            .scaledToFill()
                                            .frame(width: 48, height: 48)
                                            .clipShape(Circle())
                                    case .failure(_):
                                        Image(systemName: "exclamationmark.triangle")
                                            .resizable()
                                            .scaledToFit()
                                            .frame(width: 24, height: 24)
                                            .foregroundColor(.red)
                                            .padding(12)
                                            .background(Color.gray.opacity(0.2))
                                            .clipShape(Circle())
                                    @unknown default:
                                        EmptyView()
                                    }
                                }
                                
                                VStack(alignment: .leading) {
                                    Text(emb.nombre)
                                        .font(.body)
                                    Text(emb.matricula)
                                        .font(.caption)
                                        .foregroundColor(.secondary)
                                }
                                Spacer()
                            }
                            .padding(8) // separa un poco el contenido de los bordes
                            .frame(maxWidth: .infinity)
                            // Aquí aplicas el borde a toda la fila
                            .background(
                                RoundedRectangle(cornerRadius: 8)
                                    .stroke(
                                        emb.idEmbarcacion == selectedEmbarcacionId
                                        ? Color.blue
                                        : Color.clear,
                                        lineWidth: 5
                                    )
                            )
                        }
                        .buttonStyle(.plain) // para que no aparezca el estilo por defecto
                        .listRowInsets(EdgeInsets()) // elimina insets del List
                        .listRowSeparator(.hidden)   // opcional, si no quieres la línea separadora
                    }
                
                // Botón "Aceptar" deshabilitado si no se ha seleccionado ninguna embarcación
                Button(action: {
                    onAccept()
                }) {
                    Text("Aceptar")
                        .fontWeight(.semibold)
                        .frame(maxWidth: .infinity)
                        .padding()
                        .foregroundColor(.white)
                        .background(
                            selectedEmbarcacionId == 0
                            ? Color.gray
                            : Color.blue
                        )
                        .cornerRadius(10)
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 16)
                .disabled(selectedEmbarcacionId == 0)
            }
        }
    }
}
private let primaryColor = Color(red: 5/255, green: 22/255, blue: 56/255)   // azul‑marino

// 2) Un estilo reutilizable para los TextField
struct BorderedField: ViewModifier {
    func body(content: Content) -> some View {
        content
            .padding(.horizontal, 12)
            .frame(height: 44)
            .background(
                RoundedRectangle(cornerRadius: 4)
                    .stroke(Color.gray.opacity(0.4), lineWidth: 1)
            )
    }
}
// MARK: - UbicacionPesoSheet
struct UbicacionPesoSheet: View {
    @Binding var ubicacion: String
    @Binding var peso: String
    let onAccept: () -> Void
    let onCancel: () -> Void
    
    var body: some View {
        VStack(spacing: 24) {
            // ---------- TÍTULO ----------
            Text("Ingrese su ubicación y el peso")
                .font(.title3)
                .fontWeight(.semibold)
                .foregroundColor(primaryColor)
                .multilineTextAlignment(.center)
            
            // ---------- CAMPOS ----------
            VStack(spacing: 12) {
                TextField("Ubicación", text: $ubicacion)
                    .modifier(BorderedField())
                
                TextField("Peso (Tn)", text: $peso)
                    .keyboardType(.decimalPad)
                    .modifier(BorderedField())
            }
            .padding(.horizontal, 8)
            
            // ---------- BOTONES ----------
            HStack(spacing: 16) {
                Button(action: onAccept) {
                    Text("Aceptar")
                        .fontWeight(.semibold)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(primaryColor)
                        .foregroundColor(.white)
                        .clipShape(Capsule())
                }
                
                Button(action: onCancel) {
                    Text("Cancelar")
                        .fontWeight(.semibold)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(Color.gray.opacity(0.2))
                        .foregroundColor(primaryColor)
                        .clipShape(Capsule())
                }
            }
            .padding(.horizontal, 4)
        }
        .padding(.vertical, 24)
        .padding(.horizontal, 20)
    }
}

// MARK: - PesoSheet
struct PesoSheet: View {
    @Binding var peso: String
    let onAccept: () -> Void
    let onCancel: () -> Void
    
    var body: some View {
        VStack(spacing: 24) {
            Text("Peso de la nueva pesca")
                .font(.title3)
                .fontWeight(.semibold)
                .foregroundColor(primaryColor)
                .multilineTextAlignment(.center)
            
            TextField("Peso (Tn)", text: $peso)
                .keyboardType(.decimalPad)
                .modifier(BorderedField())
                .padding(.horizontal, 8)
            
            HStack(spacing: 16) {
                Button(action: onAccept) {
                    Text("Aceptar")
                        .fontWeight(.semibold)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(primaryColor)
                        .foregroundColor(.white)
                        .clipShape(Capsule())
                }
                
                Button(action: onCancel) {
                    Text("Cancelar")
                        .fontWeight(.semibold)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(Color.gray.opacity(0.2))
                        .foregroundColor(primaryColor)
                        .clipShape(Capsule())
                }
            }
            .padding(.horizontal, 4)
        }
        .padding(.vertical, 24)
        .padding(.horizontal, 20)
    }
}

// MARK: - Data Extension para armar multipart
extension Data {
    mutating func append(_ string: String) {
        if let data = string.data(using: .utf8) {
            append(data)
        }
    }
}
struct CustomModal<Content: View>: View {
    @Binding var isPresented: Bool
    let content: Content
    
    init(isPresented: Binding<Bool>, @ViewBuilder content: () -> Content) {
        self._isPresented = isPresented
        self.content = content()
    }
    
    var body: some View {
        if isPresented {
            GeometryReader { proxy in
                ZStack {
                    // Fondo semitransparente que tapa todo, incluyendo la barra superior
                    Color.black.opacity(0.5)
                        .ignoresSafeArea()
                    
                    // Contenedor del contenido
                    VStack {
                        content
                    }
                    // Ajustas el ancho del modal para que no sea tan ancho (por ej. 80% de la pantalla)
                    .frame(width: proxy.size.width * 0.8)
                    .padding(.vertical, 20)
                    .background(Color.white)
                    .cornerRadius(12)
                    .shadow(radius: 10)
                    // Centrar en medio de la pantalla
                    .position(x: proxy.size.width / 2,
                              y: proxy.size.height / 2)
                }
                .animation(.easeInOut, value: isPresented)
            }
        }
    }
}
struct ConfirmDialogView: View {
    let title: String
    let onConfirm: () -> Void
    let onCancel: () -> Void
    
    var body: some View {
        VStack(spacing: 20) {
            Text(title)
                .font(.title3)
                .fontWeight(.semibold)
                .multilineTextAlignment(.center)
                .frame(maxWidth: .infinity, alignment: .center)
            
            HStack(spacing: 20) {
                // Botón "Sí"
                Button(action: { onConfirm() }) {
                    Text("Sí")
                        .fontWeight(.semibold)
                        .frame(minWidth: 60)
                        .padding()
                        .foregroundColor(.white)
                        .background(Color.blue)
                        .cornerRadius(8)
                }
                
                // Botón "No"
                Button(action: { onCancel() }) {
                    Text("No")
                        .fontWeight(.semibold)
                        .frame(minWidth: 60)
                        .padding()
                        .foregroundColor(.white)
                        .background(Color.gray)
                        .cornerRadius(8)
                }
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 20)
    }
}
private let alertColor   = Color.red
private let okColor      = Color.blue     // o celeste si prefieres
private let cardRadius: CGFloat = 12

struct ResultModalView: View {
    let isAlert: Bool
    let species: String
    let count: Int
    let fotoUrl: String
    let onAccept: () -> Void
    
    var body: some View {
        VStack(spacing: 20) {
            
            // ---------- TÍTULO ----------
            Text(isAlert ? "ALERTA" : "SIN INFRACCIONES")
                .font(.title3)
                .fontWeight(.bold)
                .foregroundColor(isAlert ? alertColor : okColor)
                .multilineTextAlignment(.center)
            
            // ---------- CONTENIDO ----------
            if isAlert {
                VStack(spacing: 8) {
                    Text("Especie: \(species)")
                    Text("Cantidad: \(count)")
                    
                    // Foto (si la URL es válida)
                    if let url = URL(string: fotoUrl) {
                        AsyncImage(url: url) { phase in
                            switch phase {
                            case .empty:
                                ProgressView()
                            case .success(let image):
                                image
                                    .resizable()
                                    .scaledToFill()
                                    .frame(maxWidth: 180, maxHeight: 120)
                                    .clipped()
                                    .cornerRadius(6)
                            default:
                                Image(systemName: "photo")
                                    .resizable()
                                    .scaledToFit()
                                    .frame(width: 80, height: 80)
                                    .foregroundColor(.gray)
                            }
                        }
                    }
                }
                .font(.body)
                .multilineTextAlignment(.center)
            } else {
                Text("No hay infracciones.")
                    .multilineTextAlignment(.center)
            }
            
            // ---------- BOTÓN ----------
            Button("Aceptar", action: onAccept)
                .fontWeight(.semibold)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
                .background(isAlert ? alertColor : okColor)
                .foregroundColor(.white)
                .clipShape(Capsule())
        }
        .padding(.vertical, 28)
        .padding(.horizontal, 24)
    }
}
struct AnotherPescaModalView: View {
    let onYes: () -> Void
    let onNo: () -> Void
    
    var body: some View {
        VStack(spacing: 24) {
            Text("¿Inspeccionar otra pesca?")
                .font(.title3)
                .fontWeight(.semibold)
                .multilineTextAlignment(.center)
            
            HStack(spacing: 16) {
                Button("Sí", action: onYes)
                    .fontWeight(.semibold)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(primaryColor)
                    .foregroundColor(.white)
                    .clipShape(Capsule())
                
                Button("No", action: onNo)
                    .fontWeight(.semibold)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(Color.gray.opacity(0.2))
                    .foregroundColor(primaryColor)
                    .clipShape(Capsule())
            }
        }
        .padding(.vertical, 28)
        .padding(.horizontal, 24)
    }
}
extension UIImage: Identifiable {
    public var id: UUID { UUID() }
}
