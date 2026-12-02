//
//  AppEnVedaApp.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

@main
struct AppEnVedaApp: App {
    @StateObject private var coordinator = NavigationCoordinator()
    @StateObject private var appViewModel = AppViewModel()
    
    var body: some Scene {
        WindowGroup {
            ContentView()  // Esta vista contendrá el NavigationStack
                .environmentObject(coordinator)
                .environmentObject(appViewModel)
        }
    }
}
