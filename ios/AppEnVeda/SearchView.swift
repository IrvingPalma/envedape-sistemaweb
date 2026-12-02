//
//  SearchView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//
enum FilterType: String {
    case masRecientes = "mas_recientes"
    case embarcacion = "embarcacion"
    case infractores = "infractores"
}


import SwiftUI

struct SearchView: View {
    // Instanciamos el ViewModel. Puedes inyectarlo con @StateObject si quieres
    // que viva mientras esta vista esté activa.
    @ObservedObject var viewModel: SearchViewModel
    @EnvironmentObject var coordinator: NavigationCoordinator
    var body: some View {
        VStack {
            // Filtros (botones)
            HStack(spacing: 10) {
                FilterButton(
                    title: "Más Recientes",
                    isSelected: viewModel.selectedFilter == .masRecientes
                ) {
                    viewModel.selectedFilter = .masRecientes
                }
                
                FilterButton(
                    title: "Embarcación",
                    isSelected: viewModel.selectedFilter == .embarcacion
                ) {
                    viewModel.selectedFilter = .embarcacion
                }
                
                FilterButton(
                    title: "Infractores",
                    isSelected: viewModel.selectedFilter == .infractores
                ) {
                    viewModel.selectedFilter = .infractores
                }
            }
            .padding()
            
            // Lista de inspecciones
            List {
                ForEach(Array(viewModel.inspecciones.enumerated()), id: \.element.id) { index, inspeccion in
                    VStack(spacing: 0) {
                        InspeccionRow(inspeccion: inspeccion)
//                            .onTapGesture {
//                                coordinator.push(.inspeccionDetail(id: inspeccion.id))
//                            }
                        
                        // Aseguramos que haya un Divider “invisible” en la última fila
                        // para que la altura de todas sea consistente
                        Divider()
                            .frame(height: 2)
                            .background(Color.black)
                            .opacity(index < viewModel.inspecciones.count - 1 ? 1 : 0)
                    }
                    .listRowSeparator(.hidden)
                    // Remueve los insets para alinear todo el contenido a la izquierda y derecha
                    .listRowInsets(EdgeInsets(top: 0, leading: 0, bottom: 0, trailing: 0))
                }
            }
            .listStyle(.plain)
        }
        .onAppear {
            // Cuando aparece la vista, cargamos la data
            viewModel.fetchInspecciones()
        }
    }
}
struct FilterButton: View {
    let title: String
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            Text(title)
                .foregroundColor(isSelected ? .white : .black)
                .padding(.vertical, 8)
                .padding(.horizontal, 16)
                .background(isSelected ? Color.blue : Color.gray.opacity(0.2))
                .cornerRadius(8)
        }
    }
}
struct InspeccionRow: View {
    let inspeccion: InspeccionDTO
    @EnvironmentObject var coordinator: NavigationCoordinator
    private let darkGreen = Color(red: 0.0, green: 0.45, blue: 0.0)
    
    var body: some View {
        HStack(alignment: .center, spacing: 12) {
            // Imagen
            AsyncImage(url: URL(string: inspeccion.urlFoto)) { phase in
                switch phase {
                case .empty:
                    ProgressView()
                        .frame(width: 60, height: 60)
                case .success(let image):
                    image
                        .resizable()
                        .scaledToFill()
                        .frame(width: 60, height: 60)
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                case .failure(_):
                    Image(systemName: "photo")
                        .resizable()
                        .scaledToFit()
                        .frame(width: 60, height: 60)
                @unknown default:
                    EmptyView()
                }
            }
            
            VStack(alignment: .leading, spacing: 6) {
                // Información principal
                Text(inspeccion.nombreEmbarcacion)
                    .font(.headline)
                
                Text("Inspeccionada el: \(inspeccion.fecha)")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                
                Text("No. Matrícula: \(inspeccion.matricula)")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
                
                // Indicador de resultado
                if inspeccion.resultado {
                    HStack {
                        Image(systemName: "xmark.circle")
                            .foregroundColor(.red)
                        Text("Presentó pesca de especie en veda")
                            .foregroundColor(.red)
                            .font(.footnote)
                            .bold()
                    }
                } else {
                    HStack {
                        Image(systemName: "checkmark.circle")
                            .foregroundColor(darkGreen)
                        Text("No presentó capturas en veda en la última inspección")
                            .foregroundColor(darkGreen)
                            .font(.footnote)
                            .bold()
                    }
                }
                
                // Botón "Ver Detalle"
                Button(action: {
                    coordinator.push(.inspeccionDetail(id: inspeccion.id))
                }) {
                    Text("Ver Detalle")
                        .font(.footnote)
                        .bold()
                        .foregroundColor(.white)
                        .padding(.vertical, 8)
                        .padding(.horizontal, 16)
                        .background(Color.blue)
                        .cornerRadius(20)
                }
                .padding(.top, 8)
            }
        }
        .padding(.vertical, 8)
    }
}
