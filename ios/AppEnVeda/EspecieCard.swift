//
//  EspecieCard.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct EspecieCard: View {
    let especie: EspecieConPeriodoVeda
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            AsyncImage(url: URL(string: especie.urlFoto)) { image in
                image.resizable().aspectRatio(contentMode: .fill)
            } placeholder: {
                Color.gray.opacity(0.2)
            }
            .frame(width: 240, height: 390)
            .clipped()
            .cornerRadius(20)
            .overlay(
                VStack(alignment: .leading, spacing: 6) {
                    Text("\(especie.nombreComun)")
                        .font(.subheadline.bold())
                    Text(especie.nombreCientifico)
                        .italic()
                        .font(.caption)
                    
                    HStack(spacing: 6) {
                        Label(especie.fechaInicio, systemImage: "calendar")
                            .font(.caption)
                        Label(especie.ubicacion, systemImage: "mappin.and.ellipse")
                            .font(.caption)
                    }
                }
                    .padding()
                    .foregroundColor(.white)
                    .background(Color.black.opacity(0.6))
                    .cornerRadius(12)
                    .padding(6),
                alignment: .bottomLeading
            )
        }
        .frame(width: 220)
    }
}
