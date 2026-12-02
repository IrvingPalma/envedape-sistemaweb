import SwiftUI

struct SpeciesDetailView: View {
    let speciesId: Int
    
    // Datos de la especie
    @State private var nombreComun: String = ""
    @State private var nombreCientifico: String = ""
    @State private var descripcion: String = ""
    @State private var habitat: String = ""
    @State private var anatomia: String = ""
    @State private var urlFoto: String = ""
    @State private var isFavorite: Bool = false
    
    // Sección seleccionada
    @State private var selectedSection: String = "descripcion"
    
    // Dependencias externas para tokens y navegación
    @EnvironmentObject var appViewModel: AppViewModel
    @EnvironmentObject var coordinator: NavigationCoordinator
    
    var body: some View {
        VStack(spacing: 0) {
            
            // Encabezado personalizado
            HStack {
                // Flecha atrás
                Button(action: {
                    coordinator.pop()
                }, label: {
                    Image(systemName: "arrow.left")
                        .foregroundColor(.blue)
                        .font(.title2)
                })
                
                Spacer()
                
                Text("Información de la especie")
                    .font(.headline)
                
                Spacer()
                
                // Ícono estrella (favorito)
                Button(action: {
                    toggleFavoriteStatus()
                }, label: {
                    Image(systemName: isFavorite ? "star.fill" : "star")
                        .foregroundColor(.yellow)
                        .font(.title2)
                })
            }
            .padding()
            .background(Color.white)
            
            Divider()
            
            // Contenido principal en un ScrollView
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    
                    // Imagen principal
                    AsyncImage(url: URL(string: urlFoto)) { phase in
                        if let img = phase.image {
                            img
                                .resizable()
                                .scaledToFill()
                                .frame(maxWidth: .infinity)
                                .frame(height: 200)
                                .clipped()
                        } else {
                            Color.gray.opacity(0.3)
                                .frame(height: 200)
                        }
                    }
                    
                    // Nombre común y científico
                    Text(nombreComun)
                        .font(.title.bold())
                        .padding(.top, 8)
                    Text(nombreCientifico)
                        .font(.title3.italic())
                        .foregroundColor(.secondary)
                    
                    // Botones de sección
                    HStack(spacing: 16) {
                        SectionButton(
                            title: "Descripción",
                            isSelected: selectedSection == "descripcion"
                        ) {
                            selectedSection = "descripcion"
                        }
                        
                        SectionButton(
                            title: "Hábitat",
                            isSelected: selectedSection == "habitat"
                        ) {
                            selectedSection = "habitat"
                        }
                        
                        SectionButton(
                            title: "Anatomía",
                            isSelected: selectedSection == "anatomia"
                        ) {
                            selectedSection = "anatomia"
                        }
                    }
                    .padding(.top, 4)
                    
                    // Texto según la sección elegida
                    Text(currentText)
                        .padding(.top, 8)
                    
                    Spacer()
                }
                .padding(.horizontal)
                .padding(.bottom, 32)
            }
        }
        .navigationBarBackButtonHidden(true)
        .onAppear {
            fetchSpeciesDetails()
        }
    }
    
    // Muestra el texto según la sección elegida
    private var currentText: String {
        switch selectedSection {
        case "descripcion": return descripcion
        case "habitat": return habitat
        case "anatomia": return anatomia
        default: return ""
        }
    }
    
    // Llamar al backend para obtener detalles
    func fetchSpeciesDetails() {
        let token = appViewModel.token
        let inspectorId = appViewModel.inspectorId ?? 0
        
        guard let url = URL(string: "\(ApiConfig.baseUrl)/api/especies/\(speciesId)?inspectorId=\(inspectorId)") else { return }
        
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            guard let data = data, error == nil else { return }
            do {
                // Asumimos que el JSON es { nombreComun, nombreCientifico, descripcion, habitat, anatomia, favorita, urlFoto }
                if let json = try JSONSerialization.jsonObject(with: data, options: []) as? [String:Any] {
                    DispatchQueue.main.async {
                        self.nombreComun = json["nombreComun"] as? String ?? ""
                        self.nombreCientifico = json["nombreCientifico"] as? String ?? ""
                        self.descripcion = json["descripcion"] as? String ?? ""
                        self.habitat = json["habitat"] as? String ?? ""
                        self.anatomia = json["anatomia"] as? String ?? ""
                        self.isFavorite = json["favorita"] as? Bool ?? false
                        self.urlFoto = json["urlFoto"] as? String ?? ""
                    }
                }
            } catch {
                print("Error decoding species detail:", error)
            }
        }.resume()
    }
    
    // Cambiar estado de favorito
    func toggleFavoriteStatus() {
        let token = appViewModel.token
        let inspectorId = appViewModel.inspectorId ?? 0
        
        guard let url = URL(string: "\(ApiConfig.baseUrl)/api/especies/favoritas") else { return }
        
        let payload: [String: Any] = [
            "inspectorId": inspectorId,
            "especieId": speciesId,
            "favorita": !isFavorite
        ]
        
        do {
            let body = try JSONSerialization.data(withJSONObject: payload, options: [])
            var request = URLRequest(url: url)
            request.httpMethod = "POST"
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
            request.setValue("application/json; charset=utf-8", forHTTPHeaderField: "Content-Type")
            request.httpBody = body
            
            URLSession.shared.dataTask(with: request) { data, response, error in
                guard error == nil else { return }
                if let httpRes = response as? HTTPURLResponse, httpRes.statusCode == 200 {
                    DispatchQueue.main.async {
                        self.isFavorite.toggle()
                    }
                }
            }.resume()
        } catch {
            print("Error preparing favorite payload:", error)
        }
    }
}

// Botón reutilizable para secciones
struct SectionButton: View {
    let title: String
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.callout.bold())
                .padding(.horizontal, 12)
                .padding(.vertical, 6)
                .foregroundColor(isSelected ? .white : .black)
                .background(isSelected ? Color.blue : Color.gray.opacity(0.2))
                .cornerRadius(12)
        }
    }
}
