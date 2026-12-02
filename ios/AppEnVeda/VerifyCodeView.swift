//
//  VerifyCodeView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct VerifyCodeView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    let email: String
    
    @State private var code: String = ""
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
                    Text("Verificación de código")
                        .font(.system(size: 24, weight: .bold))
                        .foregroundColor(.white)
                    
                    TextField("Código de 6 dígitos", text: $code)
                        .keyboardType(.numberPad)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(12)
                        .padding(.horizontal)
                    
                    Button(action: {
                        verificarCodigo()
                    }) {
                        if isLoading {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                .frame(height: 50)
                                .frame(maxWidth: .infinity)
                        } else {
                            Text("VERIFICAR")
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
    
    func verificarCodigo() {
        guard code.count == 6 else {
            alertMessage = "Por favor, ingresa el código de 6 dígitos"
            showAlert = true
            return
        }
        
        isLoading = true
        
        ApiService.verificarCodigo(email: email, code: code) { result in
            DispatchQueue.main.async {
                isLoading = false
                switch result {
                case .success(let success):
                    if success {
                        coordinator.push(.resetPassword(email: email, codigo: code))
                    } else {
                        alertMessage = "Código de recuperación inválido"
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
