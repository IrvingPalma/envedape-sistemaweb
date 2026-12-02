import SwiftUI

struct ContentView: View {
    @EnvironmentObject var coordinator: NavigationCoordinator
    @EnvironmentObject var appViewModel: AppViewModel
    var body: some View {
        NavigationStack(path: $coordinator.path) {
            WelcomeView()
                .environmentObject(coordinator)
                .navigationDestination(for: MyRoute.self) { route in
                    switch route {
                    case .inicio:
                        WelcomeView().environmentObject(coordinator)
                    case .login:
                        LoginView().environmentObject(coordinator)
                    case .mainTabs:
                        MainTabsView()
                            .environmentObject(coordinator)
                            .environmentObject(appViewModel)
                    case .home:
                        HomeView().environmentObject(coordinator)
                    case .recoverPassword:
                        RecoverPasswordView().environmentObject(coordinator)
                    case .verificarCodigo(let email):
                        VerifyCodeView(email: email).environmentObject(coordinator)
                    case .resetPassword(let email, let codigo):
                        ResetPasswordView(email: email, codigo: codigo).environmentObject(coordinator)
                    case .speciesDetail(let id):
                        SpeciesDetailView(speciesId: id)
                    case .search:
                        SearchView(viewModel: SearchViewModel(appViewModel: appViewModel))
                            .environmentObject(coordinator)
                            .environmentObject(appViewModel)
                    case .inspeccionDetail(let id):
                        InspeccionDetailView(inspeccionId: id)
                            .environmentObject(coordinator)
                            .environmentObject(appViewModel)
                    }
                }
        }
    }
}
