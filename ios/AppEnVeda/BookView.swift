//
//  BookView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct BookView: View {
    @StateObject private var vm = BookViewModel()
    
    @EnvironmentObject var appViewModel: AppViewModel        // para leer el token e inspectorId
    @EnvironmentObject var coordinator: NavigationCoordinator // para navegar a .speciesDetail
    
    // Supón que guardas inspectorId como Int, si es Long, podrías transformarlo
    var inspectorId: Int { Int(appViewModel.inspectorId ?? 0) }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                
                // Sección "Mis favoritos"
                Text("Mis favoritos")
                    .font(.title2.bold())
                    .padding(.horizontal)
                
                if vm.favoriteSpecies.isEmpty {
                    Text("No tienes especies favoritas.")
                        .padding(.horizontal)
                } else {
                    // Flechas y pager
                    HStack(spacing: 8) {
                        // Flecha izquierda
                        Button {
                            withAnimation {
                                if vm.currentFavoriteIndex > 0 {
                                    vm.currentFavoriteIndex -= 1
                                }
                            }
                        } label: {
                            Image(systemName: "chevron.left.circle.fill")
                                .font(.system(size: 24))
                                .foregroundColor(.blue)
                        }
                        
                        // Pager con TabView
                        TabView(selection: $vm.currentFavoriteIndex) {
                            ForEach(vm.favoriteSpecies.indices, id: \.self) { i in
                                FavoriteSpeciesCard(species: vm.favoriteSpecies[i]) {
                                    // Navegar al detalle
                                    coordinator.push(.speciesDetail(id: vm.favoriteSpecies[i].id))
                                }
                                .padding(.vertical, 8)
                                .tag(i)
                            }
                        }
                        .frame(width: 250, height: 200)
                        .tabViewStyle(.page(indexDisplayMode: .never))
                        
                        // Flecha derecha
                        Button {
                            withAnimation {
                                if vm.currentFavoriteIndex < vm.favoriteSpecies.count - 1 {
                                    vm.currentFavoriteIndex += 1
                                }
                            }
                        } label: {
                            Image(systemName: "chevron.right.circle.fill")
                                .font(.system(size: 24))
                                .foregroundColor(.blue)
                        }
                    }
                    .frame(maxWidth: .infinity)
                    
                    // Nombre común y científico de la especie actual
//                    let currentIndex = vm.currentFavoriteIndex
//                    if currentIndex < vm.favoriteSpecies.count {
//                        let spec = vm.favoriteSpecies[currentIndex]
//                        VStack {
//                            Text(spec.nombreComun)
//                                .font(.headline)
//                            Text(spec.nombreCientifico)
//                                .font(.subheadline)
//                                .italic()
//                        }
//                        .onTapGesture {
//                            // Ir al detalle si el user toca el texto
//                            coordinator.push(.speciesDetail(id: spec.id))
//                        }
//                    }
                }
                
                // Sección "Todas las especies"
                Text("Todas las especies")
                    .font(.title2.bold())
                    .padding(.horizontal)
                
                if vm.allSpecies.isEmpty {
                    Text("No hay especies disponibles.")
                        .padding(.horizontal)
                } else {
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 16) {
                            ForEach(vm.allSpecies) { species in
                                AllSpeciesCard(species: species) {
                                    coordinator.push(.speciesDetail(id: species.id))
                                }
                            }
                        }
                        .padding(.horizontal)
                    }
                }
            }
            .padding(.top, 16)
        }
        .onAppear {
            let token = appViewModel.token
            vm.fetchFavoriteSpecies(token: token, inspectorId: inspectorId)
            vm.fetchAllSpecies(token: token)
        }
    }
}
