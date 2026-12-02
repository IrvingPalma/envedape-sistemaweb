//
//  RecoverPasswordView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct RecoverPasswordView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    @State private var email: String = ""
    @State private var isLoading = false
    @State private var showAlert = false
    @State private var alertMessage = ""
    
    var body: some View {
        ZStack {
            LinearGradient(
                gradient: Gradient(colors: [Color.blue, Color.white]),
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()
            
            VStack(spacing: 24) {
                // Botón de retroceso
                HStack {
                    Button(action: {
                        coordinator.pop()
                    }) {
                        Image(systemName: "arrow.left")
                            .foregroundColor(.white)
                            .font(.title2)
                            .padding()
                    }
                    Spacer()
                }
                
                Spacer()
                VStack(spacing: 16) {
                    Text("Recuperación de contraseña")
                        .font(.system(size: 24, weight: .bold))
                        .foregroundColor(.white)
                    
                    TextField("Correo", text: $email)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(12)
                        .padding(.horizontal)
                    
                    Button(action: {
                        sendRecovery()
                    }) {
                        if isLoading {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                .frame(height: 50)
                                .frame(maxWidth: .infinity)
                        } else {
                            Text("ENVIAR")
                                .fontWeight(.bold)
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .frame(height: 50)
                                .background(Color("CustomButtonColor"))
                                .cornerRadius(30)
                        }
                    }
                    .padding(.top, 30)
                    .padding(.horizontal)
                    
                    Spacer()
                }
            }
            .padding(.top, 30)
        }
        .navigationBarBackButtonHidden(true)
        .alert(isPresented: $showAlert) {
            Alert(title: Text("Aviso"), message: Text(alertMessage), dismissButton: .default(Text("OK")))
        }
    }
    
    func sendRecovery() {
        guard !email.isEmpty else {
            alertMessage = "Por favor, ingresa tu correo"
            showAlert = true
            return
        }
        
        isLoading = true
        
        ApiService.recuperarPassword(email: email) { result in
            DispatchQueue.main.async {
                isLoading = false
                switch result {
                case .success(let success):
                    if success {
                        coordinator.push(.verificarCodigo(email: email))
                    } else {
                        alertMessage = "Usuario no encontrado"
                        showAlert = true
                    }
                case .failure:
                    alertMessage = "Error al conectar con el servidor"
                    showAlert = true
                }
            }
        }
    }
}
