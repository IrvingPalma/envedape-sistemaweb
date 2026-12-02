//
//  EspecieCalCard.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct EspecieCalCard: View {
    let especie: EspecieVedaDTO
    
    var body: some View {
        HStack(spacing: 16) {
            // Imagen a la izquierda
            // Imagen más grande, esquinas redondeadas
            AsyncImage(url: URL(string: especie.urlFoto)) { phase in
                if let image = phase.image {
                    image
                        .resizable()
                        .scaledToFill()     // "centerCrop" estilo Android
                        .frame(width: 120, height: 120)
                        .clipShape(RoundedRectangle(cornerRadius: 12)) // esquinas redondeadas
                } else {
                    // Placeholder
                    Color.gray.opacity(0.2)
                        .frame(width: 120, height: 120)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
            }
            
            // Recuadro azul a la derecha
            VStack(alignment: .leading, spacing: 8) {
                Text(especie.nombreComun)
                    .font(.headline)
                
                HStack {
                    Image(systemName: "calendar")
                    Text("\(especie.fechaInicio) - \(especie.fechaFin)")
                }
                .font(.subheadline)
            }
            .foregroundColor(.white)
            .padding(10)
            .background(Color.blue)
            .cornerRadius(12)
            .frame(minWidth: 240, maxWidth: .infinity, alignment: .leading)
        }
        .padding(.horizontal, 16)
       // .frame(maxWidth: .infinity, alignment: .center)
        .padding(.vertical, 8)
    }
}
