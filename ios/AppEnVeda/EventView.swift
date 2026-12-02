//
//  EventView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct EventView: View {
    @StateObject private var vm = EventViewModel()
    @EnvironmentObject var appViewModel: AppViewModel
    
    var body: some View {
        VStack(spacing: 16) {
            // Barra de mes
            HStack {
                // Flecha izquierda
                Button(action: {
                    let newMonth = vm.currentMonth == 1 ? 12 : (vm.currentMonth - 1)
                    vm.currentMonth = newMonth
                    vm.fetchEspeciesByMonth(token: appViewModel.token, month: newMonth)
                }) {
                    Image(systemName: "chevron.left")
                        .font(.title2)
                        .padding(.horizontal)
                }
                
                Text(vm.getMonthNameES(vm.currentMonth))
                    .font(.title3.bold())
                
                // Flecha derecha
                Button(action: {
                    let newMonth = vm.currentMonth == 12 ? 1 : (vm.currentMonth + 1)
                    vm.currentMonth = newMonth
                    vm.fetchEspeciesByMonth(token: appViewModel.token, month: newMonth)
                }) {
                    Image(systemName: "chevron.right")
                        .font(.title2)
                        .padding(.horizontal)
                }
            }
            .padding(.top, 16)
            
            Text("Lista general")
                .font(.headline)
            
            if vm.isEmpty {
                Text("No hay especies en veda para este mes.")
                    .foregroundColor(.secondary)
                    .padding()
                Spacer()
            } else {
                ScrollView {
                    VStack(spacing: 16) {
                        ForEach(vm.especies) { especie in
                            EspecieCalCard(especie: especie)
                                .frame(maxWidth: .infinity, alignment: .center)
                                .padding()
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .center)
                    .padding(.vertical)
                }
            }
        }
        .onAppear {
            vm.fetchEspeciesByMonth(token: appViewModel.token, month: vm.currentMonth)
        }
    }
}
