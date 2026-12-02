//
//  AppViewModel.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//
import SwiftUI


class AppViewModel: ObservableObject {
    @Published var isLoggedIn: Bool = false
    @Published var userName: String = ""
    @Published var url: String = ""
    @Published var token: String = ""
    @Published var inspectorId: Int?
    
    func login(username: String, password: String, completion: @escaping (Bool) -> Void) {
        ApiService.login(username: username, password: password) { result in
            DispatchQueue.main.async {
                switch result {
                case .success(let response):
                    if response.success,
                       let nombre = response.nombre,
                       let token = response.token,
                       let url = response.url,
                       let inspectorId = response.inspectorId {
                        self.isLoggedIn = true
                        self.userName = nombre
                        self.token = token
                        self.url = url
                        self.inspectorId = inspectorId
                        completion(true)
                    } else {
                        completion(false)
                    }
                case .failure(let error):
                    print("Error login:", error)
                    completion(false)
                }
            }
        }
    }
    
    func logout() {
        isLoggedIn = false
        userName = ""
        token = ""
        inspectorId = nil
    }
}
