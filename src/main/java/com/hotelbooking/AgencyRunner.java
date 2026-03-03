package com.hotelbooking;

import com.hotelbooking.grpc.AgencyGrpcClientService;
import com.hotelbooking.grpc.Offer;
import com.hotelbooking.grpc.BookingResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Scanner;

@Component
public class AgencyRunner implements CommandLineRunner {

    private final AgencyGrpcClientService clientService;

    public AgencyRunner(AgencyGrpcClientService clientService) {
        this.clientService = clientService;
    }

    //
    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n===== Bienvenue dans le système de réservation gRPC de l'Agence =====");

        // 1. Saisie des informations de base
        System.out.print("Veuillez saisir l'identifiant de l'agence (Défaut : 4001) : ");
        String agencyId = scanner.nextLine();
        System.out.print("Veuillez saisir le mot de passe de l'agence : ");
        String password = scanner.nextLine();

        try {
            // Appeler l'interface de consultation
            List<Offer> offers = clientService.getAvailableOffers(agencyId, password, "2026-12-01", "2026-12-05", 2);
            
            if (offers.isEmpty()) {
                System.out.println("Aucune offre d'hôtel correspondante n'a été trouvée.");
                return;
            }

            System.out.println("\nOffres disponibles trouvées :");
            for (int i = 0; i < offers.size(); i++) {
                Offer o = offers.get(i);
                System.out.printf("[%d] Hôtel : %s (%d étoiles), Prix : %.2f, Type : %d lit(s) (ID Offre : %s)\n", 
                                  i, o.getNomHotel(), o.getNombreEtoiles(), o.getPrix(), o.getNombreDeLits(), o.getIdentifiantOffre());
            }

            // 2. Sélection et sauvegarde de l'image (Question 3.1)
            System.out.print("\nVeuillez saisir le numéro de l'offre à réserver : ");
            int choice = Integer.parseInt(scanner.nextLine());
            Offer selectedOffer = offers.get(choice);

            clientService.saveRoomImage(selectedOffer.getImageChambre(), "received_room_image.jpg");

            // 3. Saisie des informations personnelles
            System.out.println("\n--- Veuillez remplir les informations du client ---");
            System.out.print("Nom : ");
            String lastName = scanner.nextLine();
            System.out.print("Prénom : ");
            String firstName = scanner.nextLine();
            System.out.print("Informations de carte de crédit : ");
            String card = scanner.nextLine();

            BookingResponse res = clientService.makeReservation(agencyId, "travelagency", password, 
                                                              selectedOffer.getIdentifiantOffre(), firstName, lastName, card);

            if (res.getConfirmationSucces()) {
                System.out.println("\nRéservation réussie !");
                System.out.println("Référence de réservation : " + res.getReferenceReservation());
            } else {
                System.out.println("\nÉchec de la réservation : " + res.getMessageErreur());
            }

        } catch (Exception e) {
            System.err.println("\nErreur lors de l'appel au service gRPC : " + e.getMessage());
        }
    }
}