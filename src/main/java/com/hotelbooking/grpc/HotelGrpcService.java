package com.hotelbooking.grpc;

import com.google.protobuf.ByteString;
import com.hotelbooking.Service.AgencyService;
import com.hotelbooking.Service.HotelService;
import com.hotelbooking.Service.ReservationService;
import com.hotelbooking.entity.Hotel;
import com.hotelbooking.entity.Reservation;
import com.hotelbooking.entity.Room;
import com.hotelbooking.repository.InMemoryRepository;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@GrpcService 
public class HotelGrpcService extends HotelServiceGrpc.HotelServiceImplBase {

    private final HotelService hotelService;
    private final ReservationService reservationService;
    private final AgencyService agencyService;
    private final InMemoryRepository repository; 

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public HotelGrpcService(
            HotelService hotelService, 
            ReservationService reservationService, 
            AgencyService agencyService, 
            InMemoryRepository repository) {
        this.hotelService = hotelService;
        this.reservationService = reservationService;
        this.agencyService = agencyService;
        this.repository = repository;
    }

    // --- Service web 1: Consulter les disponibilités ---
    @Override
    public void consultDisponibilites(AvailabilityRequest request, StreamObserver<OffersResponse> responseObserver) {
        try {
            LocalDate checkIn = LocalDate.parse(request.getDateDebut().getValue());
            LocalDate checkOut = LocalDate.parse(request.getDateFin().getValue());
            
            List<Room> availableRooms = repository.findAvailableRooms(checkIn, checkOut, request.getNombreDePersonnes());

            OffersResponse.Builder responseBuilder = OffersResponse.newBuilder();

            for (Room room : availableRooms) {
                Hotel hotel = repository.findHotelById(room.getHotelId());
                if (hotel == null) continue;
                
                String generatedOfferId = String.format("OFFER_%s_%d_%d_%s_%s",
                        request.getIdentifiantAgence(),
                        hotel.getId(),
                        room.getId(),
                        checkIn.toString(),
                        checkOut.toString());
                
                Hotel.Address entityAddr = hotel.getAddress();
                Address grpcAddress = Address.newBuilder()
                        .setPays(entityAddr != null && entityAddr.getCountry() != null ? entityAddr.getCountry() : "")
                        .setVille(entityAddr != null && entityAddr.getCity() != null ? entityAddr.getCity() : "")
                        .setRue(entityAddr != null && entityAddr.getStreet() != null ? entityAddr.getStreet() : "")
                        .setNumero(entityAddr != null && entityAddr.getNumber() != null ? entityAddr.getNumber() : "")
                        .setLieuDit(entityAddr != null && entityAddr.getLieuDit() != null ? entityAddr.getLieuDit() : "")
                        .build();


                ByteString imageBytes = ByteString.EMPTY;
                if (room.getImageData() != null) {
                    imageBytes = ByteString.copyFrom(room.getImageData());
                }
                
                Offer offer = Offer.newBuilder()
                        .setIdentifiantOffre(generatedOfferId)
                        .setNombreDeLits(room.getNumberOfBeds())
                        .setDateDeDisponibilite(com.hotelbooking.grpc.Date.newBuilder().setValue(checkIn.toString()))
                        .setPrix(room.getBasePrice())
                        .setNomHotel(hotel.getName() != null ? hotel.getName() : "")
                        .setAdresseHotel(grpcAddress)
                        .setNombreEtoiles(hotel.getStars())
                        .setImageChambre(imageBytes) 
                        .build();

                responseBuilder.addOffres(offer);
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();

        } catch (NumberFormatException e) {
             responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid agency ID format.")
                    .asRuntimeException());
        } catch (StatusRuntimeException e) {
            responseObserver.onError(e);
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("An unexpected error occurred: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    // --- Service web 2: Effectuer une réservation ---
    @Override
    public void effectuerReservation(BookingRequest request, StreamObserver<BookingResponse> responseObserver) {
        try {
            Long agencyId = Long.parseLong(request.getIdentifiantAgence());
            String offerId = request.getIdentifiantOffre();

            if (!agencyService.validateAgencyCredentials(agencyId, request.getLogin(), request.getMotDePasse())) {
                 throw new StatusRuntimeException(Status.UNAUTHENTICATED.withDescription("Invalid agency credentials (ID, Login, or password)."));
            }

            AgencyService.OfferInfo offerInfo = agencyService.parseOfferId(offerId);
            if (offerInfo == null || !agencyService.isOfferValid(offerInfo)) {
                throw new StatusRuntimeException(Status.FAILED_PRECONDITION.withDescription("Offer is invalid or room is no longer available."));
            }
            
            String mainPersonName = request.getPersonnePrincipale().getNom() + " " + request.getPersonnePrincipale().getPrenom();
            String creditCardInfo = request.getPersonnePrincipale().getCreditCardInfo();

            Reservation entityReservation = reservationService.confirmReservation(
                    offerId, 
                    request.getIdentifiantAgence(),
                    mainPersonName,
                    creditCardInfo
            );

            // POJO -> Protobuf 
            BookingResponse response = BookingResponse.newBuilder()
                    .setConfirmationSucces(true)
                    .setReferenceReservation(entityReservation.getReference())
                    .setMessageErreur("")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (StatusRuntimeException e) {
            responseObserver.onError(e);
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.FAILED_PRECONDITION
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("An unexpected error occurred: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}