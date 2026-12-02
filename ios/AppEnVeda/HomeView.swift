//
//  HomeView.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct HomeView: View {
    @EnvironmentObject var appViewModel: AppViewModel
    @StateObject private var viewModel = HomeViewModel()
    
    let filtros = [
        ("MÁS CERCANAS", "mas_cercanas"),
        ("MÁS ANTIGUAS", "mas_antiguas"),
        ("UBICACIÓN", "ubicacion")
    ]
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Próximas especies en veda")
                .font(.title2.bold())
                .padding(.horizontal)
                .foregroundColor(.black)
                .padding(.bottom,10)
                .padding(.top,20)
            
            HStack {
                ForEach(filtros, id: \.1) { nombre, valor in
                    Button(action: {
                        viewModel.filtroSeleccionado = valor
                        viewModel.fetchEspecies(token: appViewModel.token)
                    }) {
                        Text(nombre)
                            .font(.system(size: 14, weight: .bold))
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                            .background(viewModel.filtroSeleccionado == valor ? Color("CustomButtonColor") : Color.gray.opacity(0.2))
                            .foregroundColor(viewModel.filtroSeleccionado == valor ? .white : .gray)
                            .cornerRadius(16)
                    }
                }
            }
            .padding(.horizontal)
            
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 32) {
                    ForEach(viewModel.especies) { especie in
                        EspecieCard(especie: especie)
                    }
                }
                .padding(.horizontal)
            }
            .frame(maxHeight: .infinity)
            .padding(.top, 20)
            
            Spacer()
        }
        .onAppear {
            viewModel.fetchEspecies(token: appViewModel.token)
        }
    }
}
