//
//  WelcomeView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct WelcomeView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    
    var body: some View {
        GeometryReader { geometry in
            ZStack {
                // Fondo degradado
                LinearGradient(
                    gradient: Gradient(colors: [Color.blue, Color.white]),
                    startPoint: .top,
                    endPoint: .bottom
                )
                .ignoresSafeArea()
                
                VStack(spacing: 0) {
                    // Fila superior: logo a la izquierda
                    HStack {
                        Image("logo_superior")
                            .resizable()
                            .aspectRatio(contentMode: .fit)
                            .frame(width: 140)
                            .padding(.top, geometry.safeAreaInsets.top + 20) // <- aquí el cambio
                            .padding(.leading, 20)
                        Spacer()
                    }
                    
                    Spacer()
                    
                    Text("Bienvenido(a) a")
                        .font(.system(size: 24))
                        .foregroundColor(.white)
                    
                    Text("EnVeda.PE")
                        .font(.system(size: 42, weight: .bold))
                        .foregroundColor(.white)
                        .padding(.top, 10)
                    
                    Button(action: {
                        coordinator.push(.login)
                    }) {
                        Text("Ingresar")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(.white)
                            .padding()
                            .frame(width: 200, height: 50)
                            .background(Color("CustomButtonColor"))
                            .cornerRadius(25)
                    }
                    .padding(.top, 50)
                    
                    Spacer()
                }
                .padding(.bottom, geometry.size.height * 0.25) // espacio proporcional a pantalla
                
                // Imagen inferior cubriendo toda la parte baja
                VStack {
                    Spacer()
                    Image("imagen_inferior")
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                        .frame(height: geometry.size.height * 0.35) // altura relativa
                        .frame(maxWidth: .infinity)
                        .clipped()
                        .ignoresSafeArea(edges: .bottom)
                }
            }
            .ignoresSafeArea()
        }
    }
}
