//
//  InspeccionDetailView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 9/04/25.
//

import SwiftUI

struct InspeccionDetailView: View {
    let inspeccionId: Int
    
    @EnvironmentObject var coordinator: NavigationCoordinator
    @EnvironmentObject var appViewModel: AppViewModel
    private let darkGreen = Color(red: 0.0, green: 0.45, blue: 0.0)
    // Instanciamos el ViewModel para esta vista
    @StateObject private var viewModel = InspeccionDetailViewModel()
    
    var body: some View {
        VStack(spacing: 0) {
            // ──────────────────────
            // Top Bar estilo Android
            // ──────────────────────
            HStack {
                Button(action: {
                    coordinator.pop()  // Regresar a la vista anterior
                }) {
                    Image(systemName: "arrow.left")
                        .foregroundColor(.white)
                }
                
                Spacer()
                
                Text("Detalle de inspección")
                    .font(.headline)
                    .foregroundColor(.white)
                
                Spacer()
               
            }
            .padding(.vertical, 12)
            .padding(.horizontal)
            .background(Color("CustomButtonColor")) // color de la barra
            .overlay(
                // Línea divisoria debajo de la barra
                Divider()
                    .frame(maxHeight: 1)
                    .background(Color.black)
                    .offset(y: 20),
                alignment: .bottom
            )
            
            // ──────────────────────
            // Contenido scrolleable
            // ──────────────────────
            ScrollView(showsIndicators: false) {
                if let detalle = viewModel.detalle {
                    VStack(alignment: .leading, spacing: 16) {
                        
                        // Imagen principal
                        AsyncImage(url: URL(string: detalle.urlFotoEmbarcacion)) { phase in
                            switch phase {
                            case .empty:
                                ProgressView()
                                    .frame(height: 200)
                                    .frame(maxWidth: .infinity)
                            case .success(let image):
                                image
                                    .resizable()
                                    .scaledToFill()
                                    .frame(height: 200)
                                    .frame(maxWidth: .infinity)
                                    .clipped()
                            case .failure(_):
                                Image(systemName: "photo")
                                    .resizable()
                                    .scaledToFit()
                                    .frame(height: 200)
                                    .frame(maxWidth: .infinity)
                            @unknown default:
                                EmptyView()
                            }
                        }
                        
                        // Datos principales
                        VStack(alignment: .leading, spacing: 4) {
                            
                            Text(detalle.nombreEmbarcacion)
                                .font(.title2)
                                .fontWeight(.semibold)
                            
                            HStack(spacing: 0) {
                                Text("Fecha de inspección: ")
                                    .font(.subheadline)
                                    .foregroundColor(.black)
                                Text(detalle.fechaInspeccion)
                                    .font(.subheadline)
                                    .foregroundColor(.secondary)
                            }
                            
                            HStack(spacing: 0) {
                                Text("Ubicación: ")
                                    .font(.subheadline)
                                    .foregroundColor(.black)
                                Text(detalle.ubicacion)
                                    .font(.subheadline)
                                    .foregroundColor(.secondary)
                            }
                            
                            
                            
                            HStack(spacing: 0) {
                                Text("Estado de veda: ")
                                    .font(.subheadline)
                                    .foregroundColor(.black)
                                Text(detalle.estadoVeda)
                                    .font(.subheadline)
                                    .foregroundColor((detalle.multas?.isEmpty == false) ? .red : darkGreen)
                            }
                            
                        }
                        
                        Divider().frame(height: 3)
                            .background(Color.black)
                        
                        // Multas o mensaje
                        if let multas = detalle.multas, !multas.isEmpty {
                            // Recorremos cada multa
                            ForEach(multas, id: \.self) { multa in
                                VStack(alignment: .leading, spacing: 8) {
                                    // Sección con íconos (pez, balanza, calendario)
                                    HStack(spacing: 30) {
                                        VStack {
                                            Image("ic_pez") // Ajusta a tus assets
                                                .resizable()
                                                .frame(width: 40, height: 40)
                                            Text(multa.nombreEspecie)
                                                .font(.headline)
                                        }
                                        .frame(maxWidth: .infinity)
                                        
                                        VStack {
                                            Image("ic_balanza")
                                                .resizable()
                                                .frame(width: 40, height: 40)
                                            Text("\(multa.peso, specifier: "%.2f") Toneladas")
                                                .font(.subheadline)
                                        }
                                        .frame(maxWidth: .infinity)
                                        
                                        VStack {
                                            Image("ic_calendario")
                                                .resizable()
                                                .frame(width: 40, height: 40)
                                            Text("Veda: \(multa.fechaInicioVeda) al \(multa.fechaFinVeda)")
                                                .font(.footnote)
                                                .multilineTextAlignment(.center)
                                        }
                                        .frame(maxWidth: .infinity)
                                    }
                                    .padding(.vertical, 8)
                                    
                                    Text("Evidencia fotográfica:")
                                        .font(.callout)
                                        .fontWeight(.medium)
                                    
                                    // Imagen de evidencia
                                    AsyncImage(url: URL(string: multa.urlFotoEvidencia)) { phase in
                                        switch phase {
                                        case .empty:
                                            ProgressView()
                                        case .success(let image):
                                            image
                                                .resizable()
                                                .scaledToFit()
                                        case .failure(_):
                                            Image(systemName: "photo")
                                        @unknown default:
                                            EmptyView()
                                        }
                                    }
                                }
                                .padding(.vertical, 8)
                                
                                Divider().frame(height: 3)
                                    .background(Color.black)
                            }
                        } else {
                            // Caso en que no hay multas
//                            Text("La embarcación no presentó casos de especies en veda.")
//                                .font(.subheadline)
//                                .foregroundColor(darkGreen)
//                                .padding(.vertical)
                        }
                        
                        // Información de la embarcación
                        Text("Información de la embarcación")
                            .font(.headline)
                            .fontWeight(.semibold)
                        
                        Text("No. Matrícula: \(detalle.matricula)")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                        
                        // Iconos: tripulantes, carga, celular
                        HStack(spacing: 30) {
                            VStack {
                                Image("ic_tripulante") // tu asset
                                    .resizable()
                                    .frame(width: 40, height: 40)
                                Text("\(detalle.tripulacion) tripulantes")
                                    .font(.footnote)
                            }.frame(maxWidth: .infinity)
                            
                            VStack {
                                Image("ic_carga")
                                    .resizable()
                                    .frame(width: 40, height: 40)
                                Text("\(detalle.carga, specifier: "%.2f") Toneladas")
                                    .font(.footnote)
                            }.frame(maxWidth: .infinity)
                            
                            VStack {
                                Image("ic_celular")
                                    .resizable()
                                    .frame(width: 40, height: 40)
                                Text("\(detalle.celular)")
                                    .font(.footnote)
                            }.frame(maxWidth: .infinity)
                        }
                        .padding(.vertical, 8)
                    }
                    .padding(.horizontal)
                    .padding(.vertical, 10)
                } else {
                    // Aún no se ha cargado (o se está cargando)
                    ProgressView("Cargando detalles...")
                        .padding()
                }
            } // ScrollView
            .background(Color.white)
        }
        .navigationBarBackButtonHidden(true)
       // .edgesIgnoringSafeArea(.top)
        .onAppear {
            // Llamamos al fetch con nuestro token (guardado en appViewModel)
            viewModel.fetchInspeccionDetalle(inspeccionId: inspeccionId, token: appViewModel.token)
        }
    }
}
