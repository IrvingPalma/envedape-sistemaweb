//
//  AllSpeciesCard.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

struct AllSpeciesCard: View {
    let species: EspecieDTO
    let onConocerMas: () -> Void
    
    var body: some View {
        VStack {
            
            
            ZStack {
                Image("libro") // tu imagen en Assets
                    .resizable()
                    .scaledToFit()
                    .frame(width: 160, height: 160)
                    .shadow(color: .gray.opacity(0.4), radius: 4, x: 0, y: 2)
                
                AsyncImage(url: URL(string: species.urlFoto)) { phase in
                    if let img = phase.image {
                        img
                            .resizable()
                            .scaledToFill()
                            .frame(width: 82, height: 82)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    } else {
                        Color.gray.opacity(0.2)
                            .frame(width: 82, height: 82)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                }
                .offset(y: -20)
                .offset(x: 7.5)
            }
            
            
            
            
            Text(species.nombreComun)
                .font(.headline)
                .foregroundColor(.primary)
                .padding(.top, 4)
            
            Button(action: {
                onConocerMas()
            }) {
                Text("CONOCER MÁS")
                    .font(.footnote.bold())
                    .foregroundColor(.white)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 6)
                    .background(Color.blue)
                    .cornerRadius(8)
            }
            .padding(.top, 8)
        }
        .frame(width: 140)
        .padding(.vertical, 8)
    }
}
