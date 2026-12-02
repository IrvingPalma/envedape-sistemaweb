//
//  SearchViewModel.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 9/04/25.
//

import SwiftUI

class SearchViewModel: ObservableObject {
    @Published var inspecciones: [InspeccionDTO] = []
    var appViewModel: AppViewModel
    init(appViewModel: AppViewModel) {
        self.appViewModel = appViewModel
    }
    
    @Published var selectedFilter: FilterType = .masRecientes {
        didSet {
            // Cada vez que cambie el filtro, volvemos a hacer la petición
            fetchInspecciones()
        }
    }
    
    // Aquí puedes configurar tu BASE_URL
    private let baseURL = "http://3.12.134.84/api"
    
    // Esta función se llama la primera vez (p.e. en onAppear)
    // y también cada vez que cambie el filtro.
    func fetchInspecciones() {
        let token = appViewModel.token
        guard let inspectorIdUnwrapped = appViewModel.inspectorId else {
            print("El inspectorId es nil")
            return
        }
//        print("Token: \(token)")
//        print("Inspectorid: \(inspectorIdUnwrapped)")
        let urlString = "\(baseURL)/inspecciones/porInspector?inspectorId=\(inspectorIdUnwrapped)&filtro=\(selectedFilter.rawValue)"
        guard let url = URL(string: urlString) else {
            print("URL mal formada: \(urlString)")
            return
        }
        
        var request = URLRequest(url: url)
        request.httpMethod = "GET"
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { [weak self] data, response, error in
            if let error = error {
                print("Error en la petición: \(error.localizedDescription)")
                return
            }
            
            if let httpResponse = response as? HTTPURLResponse {
                guard (200...299).contains(httpResponse.statusCode) else {
                    print("Error: Código de estado HTTP \(httpResponse.statusCode)")
                    return
                }
            }
            
            guard let data = data, !data.isEmpty else {
                print("La respuesta está vacía.")
                return
            }
            
            do {
                let jsonArray = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] ?? []
                var fetchedInspecciones: [InspeccionDTO] = []
                
                for item in jsonArray {
                    let id = item["id"] as? Int ?? 0
                    let nombreEmbarcacion = item["nombreEmbarcacion"] as? String ?? ""
                    let fecha = item["fecha"] as? String ?? ""
                    let resultado = item["resultado"] as? Bool ?? false
                    let matricula = item["matricula"] as? String ?? ""
                    let urlFoto = item["urlFoto"] as? String ?? ""
                    
                    let inspeccion = InspeccionDTO(
                        id: id,
                        nombreEmbarcacion: nombreEmbarcacion,
                        fecha: fecha,
                        resultado: resultado,
                        matricula: matricula,
                        urlFoto: urlFoto
                    )
                    fetchedInspecciones.append(inspeccion)
                }
                
                DispatchQueue.main.async {
                    self?.inspecciones = fetchedInspecciones
                }
            } catch {
                print("Error parseando el JSON: \(error)")
            }
        }.resume()
    }
}
