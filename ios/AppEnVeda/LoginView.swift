//
//  LoginView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct LoginView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var showPassword: Bool = false
    @EnvironmentObject var appViewModel: AppViewModel
    
    var body: some View {
        ZStack {
            // Fondo degradado azul
            LinearGradient(
                gradient: Gradient(colors: [Color.blue, Color.white]),
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()
            
            VStack(spacing: 20) {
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
                // Título
                Text("Iniciar sesión")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.top, 20)
                
                // TextField de correo
                TextField("Correo", text: $email)
                    .padding()
                    .background(Color.white)
                    .cornerRadius(12)
                    .padding(.horizontal)
                
                // SecureField con botón de mostrar contraseña
                HStack {
                    if showPassword {
                        TextField("Contraseña", text: $password)
                    } else {
                        SecureField("Contraseña", text: $password)
                    }
                    
                    Button(action: {
                        showPassword.toggle()
                    }) {
                        Image(systemName: showPassword ? "eye.slash" : "eye")
                            .foregroundColor(.gray)
                    }
                }
                .padding()
                .background(Color.white)
                .cornerRadius(12)
                .padding(.horizontal)
                
                // Botón ENTRAR
                    Button(action: {
                        if !email.isEmpty && !password.isEmpty {
                            appViewModel.login(username: email, password: password) { success in
                                if success {
                                    coordinator.push(.mainTabs)
                                } else {
                                    // Mostrar alerta si deseas
                                }
                            }
                        }
                    }) {
                        Text("ENTRAR")
                            .fontWeight(.bold)
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(Color("CustomButtonColor"))
                            .cornerRadius(30)
                            .padding(.horizontal)
                    }
                .padding(.top, 10)
                
                // ¿Olvidaste tu contraseña?
                Button(action: {
                    coordinator.push(.recoverPassword)
                }) {
                    Text("¿Olvidaste tu contraseña?")
                        .font(.system(size: 16))
                        .foregroundColor(.white)
                        .padding(.top, 10)
                        .bold()
                }
                
                Spacer()
            }
            .padding(.top, 30)
            Spacer()
        }
        }
        .navigationBarBackButtonHidden(true)
    }
}
