//
//  ApiService.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import Foundation

struct ApiConfig {
    static let baseUrl = "https://frontend.salmonsand-b03866ab.eastus2.azurecontainerapps.io/api"
}

struct LoginResponse: Decodable {
    let success: Bool
    let nombre: String?
    let url: String?
    let token: String?
    let inspectorId: Int?
}

class ApiService {
    
    
    static func login(username: String, password: String, completion: @escaping (Result<LoginResponse, Error>) -> Void) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/api/login/inspector") else {
            return
        }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        let body: [String: String] = [
            "username": username,
            "password": password
        ]
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            
            guard let data = data else {
                completion(.failure(NSError(domain: "NoData", code: -1)))
                return
            }
            
            do {
                let decoded = try JSONDecoder().decode(LoginResponse.self, from: data)
                completion(.success(decoded))
            } catch {
                completion(.failure(error))
            }
        }.resume()
    }
    
    
    
    static func recuperarPassword(email: String, completion: @escaping (Result<Bool, Error>) -> Void) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/inspectores/recuperar") else { return }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        let body: [String: String] = ["correo": email]
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            
            guard let data = data else {
                completion(.failure(NSError(domain: "NoData", code: -1)))
                return
            }
            
            do {
                let json = try JSONSerialization.jsonObject(with: data, options: []) as? [String: Any]
                let success = json?["success"] as? Bool ?? false
                completion(.success(success))
            } catch {
                completion(.failure(error))
            }
        }.resume()
    }
    
    static func verificarCodigo(email: String, code: String, completion: @escaping (Result<Bool, Error>) -> Void) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/inspectores/validar-codigo") else { return }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        let body: [String: String] = [
            "correo": email,
            "codigo": code
        ]
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            
            guard let data = data else {
                completion(.failure(NSError(domain: "NoData", code: -1)))
                return
            }
            
            do {
                let json = try JSONSerialization.jsonObject(with: data, options: []) as? [String: Any]
                let success = json?["success"] as? Bool ?? false
                completion(.success(success))
            } catch {
                completion(.failure(error))
            }
        }.resume()
    }
    
    
    static func cambiarContrasena(email: String, codigo: String, nuevaContrasena: String, completion: @escaping (Result<Bool, Error>) -> Void) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/inspectores/cambiar-contrasena") else { return }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        let body: [String: String] = [
            "correo": email,
            "codigo": codigo,
            "nuevaContrasena": nuevaContrasena
        ]
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            
            guard let data = data else {
                completion(.failure(NSError(domain: "NoData", code: -1)))
                return
            }
            
            do {
                let json = try JSONSerialization.jsonObject(with: data, options: []) as? [String: Any]
                let success = json?["success"] as? Bool ?? false
                completion(.success(success))
            } catch {
                completion(.failure(error))
            }
        }.resume()
    }
    
    
}
