//
//  MainTabsView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct MainTabsView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    @EnvironmentObject var appViewModel: AppViewModel
    
    @State private var selectedTab = 0
    @State private var showLogoutAlert = false  // Estado para mostrar la alerta
    
    private var headerText: String {
        switch selectedTab {
        case 0:
            return "Bienvenido, \(appViewModel.userName)"
        case 1:
            return "Mis inspecciones"
        case 2:
            return "Inspeccionar embarcación"
        case 3:
            return "Enciclopedia marina"
        case 4:
            return "Calendario"
        default:
            return "Bienvenido, \(appViewModel.userName)"
        }
    }
    
    var body: some View {
        VStack(spacing: 0) {
            // Encabezado estilo "topBar"
            HStack {
                Text(headerText)
                    .font(.headline)
                    .padding(.leading)
                
                Spacer()
                
                // Contenedor con la imagen de perfil y el botón de logout
                HStack(spacing: 10) {
                    // Imagen de perfil cargada desde S3 mediante AsyncImage
                    AsyncImage(url: URL(string: appViewModel.url)) { phase in
                        switch phase {
                        case .empty:
                            // Mientras la imagen se carga muestra un placeholder
                            Image(systemName: "person.crop.circle")
                                .resizable()
                                .scaledToFill()
                                .frame(width: 50, height: 50)
                                .clipShape(Circle())
                        case .success(let image):
                            image
                                .resizable()
                                .scaledToFill()
                                .frame(width: 50, height: 50)
                                .clipShape(Circle())
                        case .failure:
                            // En caso de error, se muestra un placeholder
                            Image(systemName: "person.crop.circle")
                                .resizable()
                                .scaledToFill()
                                .frame(width: 50, height: 50)
                                .clipShape(Circle())
                        @unknown default:
                            Image(systemName: "person.crop.circle")
                                .resizable()
                                .scaledToFill()
                                .frame(width: 50, height: 50)
                                .clipShape(Circle())
                        }
                    }
                    
                    // Botón para cerrar sesión (con icono de puerta/salida)
                    Button {
                        showLogoutConfirmation()
                    } label: {
                        Image(systemName: "rectangle.portrait.and.arrow.right")
                            .font(.title)
                    }
                }
                .padding(.trailing)
            }
            .padding(.vertical, 10)
            .background(Color("CustomButtonColor"))
            .foregroundColor(.white)
            
            // Contenido de las tabs
            TabView(selection: $selectedTab) {
                HomeView()
                    .tabItem {
                        Image(systemName: "house")
                        Text("Home")
                    }
                    .tag(0)
                
                SearchView(viewModel: SearchViewModel(appViewModel: appViewModel))
                    .tabItem {
                        Image(systemName: "magnifyingglass")
                        Text("Inspecciones")
                    }
                    .tag(1)
                
                CameraView(selectedTab: $selectedTab)
                    .tabItem {
                        Image(systemName: "camera")
                        Text("Capturar")
                    }
                    .tag(2)
                
                BookView()
                    .tabItem {
                        Image(systemName: "book.closed")
                        Text("Enciclopedia")
                    }
                    .tag(3)
                
                EventView()
                    .tabItem {
                        Image(systemName: "calendar")
                        Text("Calendario")
                    }
                    .tag(4)
            }
        }
        .navigationBarBackButtonHidden(true)
        //.edgesIgnoringSafeArea(.top)
        .alert(isPresented: $showLogoutAlert) {
            Alert(
                title: Text("Cerrar sesión"),
                message: Text("¿Estás seguro que deseas cerrar sesión?"),
                primaryButton: .destructive(Text("Cerrar sesión"), action: {
                    // Ejecuta la acción de logout y vuelve a la pantalla raíz
                    appViewModel.logout()
                    coordinator.popToRoot()
                }),
                secondaryButton: .cancel(Text("Cancelar"))
            )
        }
    }
    
    private func showLogoutConfirmation() {
        showLogoutAlert = true
    }
}
