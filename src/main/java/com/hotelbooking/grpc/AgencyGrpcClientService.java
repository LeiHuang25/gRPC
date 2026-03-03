package com.hotelbooking.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import com.google.protobuf.ByteString;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class AgencyGrpcClientService {

    @GrpcClient("hotel-server")
    private HotelServiceGrpc.HotelServiceBlockingStub hotelStub;

    
    // Service web 1
    public List<Offer> getAvailableOffers(String agencyId, String password, String startDate, String endDate, int numPeople) {
        AvailabilityRequest request = AvailabilityRequest.newBuilder()
                .setIdentifiantAgence(agencyId)
                .setMotDePasseAgence(password)
                .setDateDebut(Date.newBuilder().setValue(startDate).build())
                .setDateFin(Date.newBuilder().setValue(endDate).build())
                .setNombreDePersonnes(numPeople)
                .build();

        OffersResponse response = hotelStub.consultDisponibilites(request);
        return response.getOffresList();
    }

    // Service web 2
    public BookingResponse makeReservation(String agencyId, String login, String password, String offerId, 
                                          String firstName, String lastName, String cardInfo) {
        BookingRequest request = BookingRequest.newBuilder()
                .setIdentifiantAgence(agencyId)
                .setLogin(login)
                .setMotDePasse(password)
                .setIdentifiantOffre(offerId)
                .setPersonnePrincipale(PrincipalPerson.newBuilder()
                        .setNom(lastName)
                        .setPrenom(firstName)
                        .setCreditCardInfo(cardInfo)
                        .build())
                .build();

        return hotelStub.effectuerReservation(request);
    }

    // Question 3.1

    public void saveRoomImage(ByteString imageBytes, String fileName) {
        if (imageBytes != null && !imageBytes.isEmpty()) {
            try (FileOutputStream fos = new FileOutputStream(fileName)) {
                fos.write(imageBytes.toByteArray());
                System.out.println("Image de la chambre sauvegardée avec succès : " + fileName);
            } catch (IOException e) {
                System.err.println("Échec de la sauvegarde de l'image : " + e.getMessage());
            }
        }
    }
}