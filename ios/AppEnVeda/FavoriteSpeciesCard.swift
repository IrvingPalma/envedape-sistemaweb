//
//  FavoriteSpeciesCard.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct FavoriteSpeciesCard: View {
    let species: EspecieDTO
    let onTap: () -> Void  // callback al tocar la card
    
    var body: some View {
        ZStack {
            AsyncImage(url: URL(string: species.urlFoto)) { phase in
                if let img = phase.image {
                    img.resizable().scaledToFill()
                } else {
                    Color.gray.opacity(0.2)
                }
            }
            .frame(width: 200, height: 200)
            .clipped()
            
            // Pequeño overlay
            VStack {
                Spacer()
                VStack {
                    Text(species.nombreComun)
                        .font(.headline)
                    Text(species.nombreCientifico)
                        .font(.footnote)
                        .italic()
                }
                .foregroundColor(.white)
                .padding(.vertical, 4)
                .frame(maxWidth: .infinity)
                .background(Color.black.opacity(0.5))
                .cornerRadius(8)
                .padding(.horizontal, 12)
                .padding(.bottom, 8)
            }
        }
        .frame(width: 200, height: 200)
        .cornerRadius(16)
        .shadow(radius: 4)
        .onTapGesture {
            onTap()
        }
    }
}
