//
//  ResetPasswordView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct ResetPasswordView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    
    let email: String
    let codigo: String
    
    @State private var nuevaContrasena: String = ""
    @State private var confirmarContrasena: String = ""
    @State private var showNew = false
    @State private var showConfirm = false
    @State private var isLoading = false
    @State private var alertMessage = ""
    @State private var showAlert = false
    
    var body: some View {
        ZStack {
            LinearGradient(
                gradient: Gradient(colors: [Color.blue, Color.white]),
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()
            
            VStack(spacing: 24) {
                // Botón retroceso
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
                    Text("Nueva contraseña")
                        .font(.system(size: 24, weight: .bold))
                        .foregroundColor(.white)
                    
                    // Campo nueva contraseña
                    HStack {
                        if showNew {
                            TextField("Nueva contraseña", text: $nuevaContrasena)
                        } else {
                            SecureField("Nueva contraseña", text: $nuevaContrasena)
                        }
                        Button(action: {
                            showNew.toggle()
                        }) {
                            Image(systemName: showNew ? "eye.slash" : "eye")
                                .foregroundColor(.gray)
                        }
                    }
                    .padding()
                    .background(Color.white)
                    .cornerRadius(12)
                    .padding(.horizontal)
                    
                    // Campo confirmar contraseña
                    HStack {
                        if showConfirm {
                            TextField("Confirmar contraseña", text: $confirmarContrasena)
                        } else {
                            SecureField("Confirmar contraseña", text: $confirmarContrasena)
                        }
                        Button(action: {
                            showConfirm.toggle()
                        }) {
                            Image(systemName: showConfirm ? "eye.slash" : "eye")
                                .foregroundColor(.gray)
                        }
                    }
                    .padding()
                    .background(Color.white)
                    .cornerRadius(12)
                    .padding(.horizontal)
                    
                    // Botón cambiar contraseña
                    Button(action: {
                        cambiarContrasena()
                    }) {
                        if isLoading {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                .frame(height: 50)
                                .frame(maxWidth: .infinity)
                        } else {
                            Text("CAMBIAR CONTRASEÑA")
                                .fontWeight(.bold)
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .frame(height: 50)
                                .background(Color("CustomButtonColor"))
                                .cornerRadius(30)
                        }
                    }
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
    
    func cambiarContrasena() {
        guard !nuevaContrasena.isEmpty && !confirmarContrasena.isEmpty else {
            alertMessage = "Completa todos los campos"
            showAlert = true
            return
        }
        
        guard nuevaContrasena == confirmarContrasena else {
            alertMessage = "Las contraseñas no coinciden"
            showAlert = true
            return
        }
        
        isLoading = true
        
        ApiService.cambiarContrasena(email: email, codigo: codigo, nuevaContrasena: nuevaContrasena) { result in
            DispatchQueue.main.async {
                isLoading = false
                switch result {
                case .success(let success):
                    if success {
                        alertMessage = "Contraseña cambiada con éxito"
                        showAlert = true
                        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                            coordinator.replaceWithLogin()
                        }
                    } else {
                        alertMessage = "Código de recuperación inválido"
                        showAlert = true
                    }
                case .failure:
                    alertMessage = "Error en el servidor"
                    showAlert = true
                }
            }
        }
    }
}
