import SwiftUI

enum MyRoute: Hashable {
    case inicio
    case login
    case home
    case mainTabs
    case recoverPassword
    case verificarCodigo(email: String)
    case speciesDetail(id: Int)
    case resetPassword(email: String, codigo: String)
    case search
    case inspeccionDetail(id: Int)
}

class NavigationCoordinator: ObservableObject {
    @Published var path = NavigationPath()
    
    // Opcional, si deseas llevar registro de la ruta actual
    @Published var currentRoute: MyRoute? = nil
    
    func push(_ route: MyRoute) {
        path.append(route)
        currentRoute = route
    }
    
    func pop() {
        if !path.isEmpty {
            path.removeLast()
            // Aquí podrías actualizar currentRoute
            // pero debes saber cuál era la ruta anterior,
            // path.last(where: ...) no es tan directo,
            // por lo general lo manejas con un stack tuyo
        }
    }
    
    func popToRoot() {
        path.removeLast(path.count)
        currentRoute = nil
    }
    
    func replaceWithLogin() {
        self.path = NavigationPath()
        self.push(.login)
    }
    
}
