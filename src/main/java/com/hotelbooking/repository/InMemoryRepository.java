package com.hotelbooking.repository;

import com.hotelbooking.entity.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryRepository {
    
    // structure de stockage
    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final Map<Long, Hotel> hotels = new ConcurrentHashMap<>();
    private final Map<Long, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Reservation> reservations = new ConcurrentHashMap<>();
    private final Map<Long, Agency> agencies = new ConcurrentHashMap<>();
    private final Map<String, HotelAgencyPrice> hotelAgencyPrices = new ConcurrentHashMap<>();
    
    // Générateur d'identifiants
    private final AtomicLong userIdCounter = new AtomicLong(1000);
    private final AtomicLong hotelIdCounter = new AtomicLong(2000);
    private final AtomicLong roomIdCounter = new AtomicLong(3000);
    private final AtomicLong agencyIdCounter = new AtomicLong(4000);
    private final AtomicLong reservationCounter = new AtomicLong(1);
    
    private final PasswordEncoder passwordEncoder;
    
    public InMemoryRepository(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    @PostConstruct
    public void init() {
        initUsers();
        initAgencies();
        initHotelsAndRooms();
        initAgencyPrices();
        System.out.println(" Initialisation de la base de données en mémoire terminée");
    }
    

    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    

    public Room findRoomByRoomId(String roomIdStr) {
        try {
            Long roomId = Long.parseLong(roomIdStr);
            return findRoomById(roomId);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    

    public boolean authenticateAgency(String agencyIdStr, String password) {
        try {
            Long agencyId = Long.parseLong(agencyIdStr);
            if (agencyId.equals(4001L) && "travelagency".equals("travelagency")) { 
                User agencyUser = findUserByUsername("travelagency");
                return agencyUser != null && matchesPassword(password, agencyUser.getPassword());
            } 
            // For other agencies, check against hardcoded passwords (as an in-memory simplification)
            if (agencyId.equals(4002L)) {
                return "happytravel123".equals(password);
            }
            if (agencyId.equals(4003L)) {
                return "globaltour123".equals(password);
            }
            
            return false;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    

    public Reservation addReservation(Reservation reservation) {
        return saveReservation(reservation);
    }
    

    public List<Hotel> findPartnerHotels(Long agencyId) {
        Agency agency = agencies.get(agencyId);
        if (agency == null || agency.getHotelIds() == null) {
            return Collections.emptyList();
        }
        return agency.getHotelIds().stream()
                .map(this::findHotelById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    
    public List<Room> findAvailableRooms(LocalDate checkIn, LocalDate checkOut, int numPeople) {
        return rooms.values().stream()
                .filter(room -> room.getNumberOfBeds() >= numPeople) 
                .filter(room -> isRoomAvailable(room.getId(), checkIn, checkOut)) 
                .collect(Collectors.toList());
    }
    

    public List<Room> findAvailableRoomsForHotel(
            Long hotelId, LocalDate checkIn, LocalDate checkOut, int numPeople) {
        
        Hotel hotel = findHotelById(hotelId);
        if (hotel == null || hotel.getRooms() == null) {
            return Collections.emptyList();
        }
        
        return hotel.getRooms().stream()
                .filter(room -> room.getNumberOfBeds() >= numPeople)
                .filter(room -> isRoomAvailable(room.getId(), checkIn, checkOut))
                .collect(Collectors.toList());
    }
    
    
    private void initUsers() {
        // client
        saveUser(new User(
            userIdCounter.incrementAndGet(),
            "zhangsan",
            passwordEncoder.encode("123456"),
            "zhangsan",
            "ROLE_CLIENT",
            true
        ));
        
        // agency
        saveUser(new User(
            agencyIdCounter.incrementAndGet(),
            "travelagency",
            passwordEncoder.encode("agency123"),
            "travelagency",
            "ROLE_AGENCY",
            true
        ));
        
        // administrateur
        saveUser(new User(
            userIdCounter.incrementAndGet(),
            "admin",
            passwordEncoder.encode("admin123"),
            "admin",
            "ROLE_ADMIN",
            true
        ));
    }
    
    private void initAgencies() {
        Agency agency1 = new Agency(
        	4001L,
            "Agence de Voyage Soleil",
            "Directeur Wang",
            "13800138000",
            "contact@sunshine.com",
            0.15, // 15% commission
            new ArrayList<>()
        );
        agencies.put(agency1.getId(), agency1);

        Agency agency2 = new Agency(
            agencyIdCounter.incrementAndGet(),
            "Bonne agence de voyage",
            "Directeur Li",
            "13900139000",
            "contact@happy.com",
            0.12, // 12% commission
            Arrays.asList(2001L, 2002L) 
        );
        agencies.put(agency2.getId(), agency2);
        

        Agency agency3 = new Agency(
            agencyIdCounter.incrementAndGet(),
            "agence de voyage mondiale",
            "Directeur Zhang",
            "13700137000",
            "contact@global.com",
            0.10, // 10% commission
            Arrays.asList(2003L) 
        );
        agencies.put(agency3.getId(), agency3);
        
        System.out.println(" Initialisé " + agencies.size() + " agence de voyage");
    }
    
    private void initHotelsAndRooms() {
    	Long hotelId1 = hotelIdCounter.incrementAndGet(); // 2001
        Long hotelId2 = hotelIdCounter.incrementAndGet(); // 2002
        Long hotelId3 = hotelIdCounter.incrementAndGet(); // 2003
    	
    	// Hôtel 1 : Grand Hôtel Paris
        Hotel hotel1 = new Hotel(
                hotelId1,
                "Grand Hôtel Paris",
                5,
                new Hotel.Address("France", "Paris", "Champs-Élysées", "123", "Près de l'Arc de Triomphe", "48.8566, 2.3522"),
                "Situé au cœur de Paris, un luxueux hôtel cinq étoiles",
                null // Rooms will be set below
            );
        
        // ajouter une pièce
        Room room11 = createRoom(hotel1.getId(), "Chambre Double de Luxe", 2, 299.99);
        Room room12 = createRoom(hotel1.getId(), "suite exécutive", 2, 499.99);
        
        hotel1.setRooms(Arrays.asList(room11, room12));
        hotels.put(hotel1.getId(), hotel1);
        
        // Hôtel 2 : Hôtel Tokyo Sakura
        Hotel hotel2 = new Hotel(
                hotelId2,
                "Hôtel Tokyo Sakura",
                4,
                new Hotel.Address("Japon", "Tokyo", "Arrondissement de Shinjuku", "456", "Près de la gare de Shinjuku", "35.6895, 139.6917"),
                "Style japonais traditionnel, près de la station de métro",
                null
            );
        
        
        Room room21 = createRoom(hotelId2, "Chambre simple standard", 1, 199.99);
        Room room22 = createRoom(hotelId2, "salle tatami de style japonais", 2, 299.99);
        
        hotel2.setRooms(Arrays.asList(room21, room22));
        hotels.put(hotel2.getId(), hotel2);
        
        // Hôtel 3 : Central Park Hotel, New York (2003)
        Hotel hotel3 = new Hotel(
            hotelId3,
            "Hôtel Central Park, New York",
            5,
            new Hotel.Address("États-Unis", "New York", "Cinquième Avenue", "789", "En face de Central Park", "40.7829, -73.9654"),
            "Chambre de luxe avec vue sur Central Park",
            null
        );
        
        Room room31 = createRoom(hotelId3, "Chambre avec vue sur Central Park", 2, 399.99);
        Room room32 = createRoom(hotelId3, "Suite Présidentielle", 3, 999.99);
        
        hotel3.setRooms(Arrays.asList(room31, room32));
        hotels.put(hotel3.getId(), hotel3);
    }
    
    private Room createRoom(Long hotelId, String type, int beds, double price) {
        Room room = new Room();
        room.setId(roomIdCounter.incrementAndGet());
        room.setHotelId(hotelId);
        room.setType(type);
        room.setNumberOfBeds(beds);
        room.setBasePrice(price);
        room.setAvailable(true);
        // TP GRPC Q3.1 
        room.setImage(new byte[1024]); 
        rooms.put(room.getId(), room);
        return room;
    }
    
    private void initAgencyPrices() {
        // Définir la stratégie de prix de l'agent (discountRate)
        
        setAgencyPrice(4001L, 2001L, 0.9);   
        setAgencyPrice(4001L, 2002L, 0.85);  
        setAgencyPrice(4001L, 2003L, 0.95); 
        
        setAgencyPrice(4002L, 2001L, 0.88);  
        setAgencyPrice(4002L, 2002L, 0.92); 
        
        setAgencyPrice(4003L, 2003L, 0.9);  
        
        System.out.println("La stratégie de tarification des agents a été initialisée.");
    }
    

    public User findUserByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
    
    
    public Long saveUser(User user) {
        if (user.getId() == null) {
            user.setId(userIdCounter.incrementAndGet());
        }
        users.put(user.getId(), user);
        return user.getId();
    }

    public Hotel findHotelById(Long id) {
        return hotels.get(id);
    }
    
    public List<Hotel> findAllHotels() {
        return new ArrayList<>(hotels.values());
    }

    public Room findRoomById(Long id) {
        return rooms.get(id);
    }

    public List<Room> findAllRooms() {
        return new ArrayList<>(rooms.values());
    }
    
    public Reservation saveReservation(Reservation reservation) {
        if (reservation.getReference() == null) {
            String ref = "RES" + String.format("%08d", reservationCounter.getAndIncrement());
            reservation.setReference(ref);
        }
        reservations.put(reservation.getReference(), reservation);
        return reservation;
    }
    

    public Agency findAgencyById(Long id) {
        return agencies.get(id);
    }
   
    public void setAgencyPrice(Long agencyId, Long hotelId, Double discountRate) {
        String key = agencyId + "-" + hotelId;
        hotelAgencyPrices.put(key, new HotelAgencyPrice(hotelId, agencyId, discountRate, null));
    }
    
    public HotelAgencyPrice getAgencyPrice(Long agencyId, Long hotelId) {
        String key = agencyId + "-" + hotelId;
        return hotelAgencyPrices.get(key);
    }
    
    public Double getPriceForAgency(Long agencyId, Long hotelId, Double basePrice) {
        HotelAgencyPrice price = getAgencyPrice(agencyId, hotelId);
        if (price != null) {
            if (price.getSpecialPrice() != null) {
                return price.getSpecialPrice();
            } else if (price.getDiscountRate() != null) {
                return basePrice * price.getDiscountRate();
            }
        }
        return basePrice;
    }
    
    public HotelAgencyPrice findAgencyPrice(Long agencyId, Long hotelId) {
        String key = agencyId + "-" + hotelId;
        return hotelAgencyPrices.get(key);
    }

    public void saveAgencyPrice(HotelAgencyPrice priceSetting) {
        String key = priceSetting.getAgencyId() + "-" + priceSetting.getHotelId();
        hotelAgencyPrices.put(key, priceSetting);
    }
    
    public void deleteAgencyPrice(HotelAgencyPrice priceSetting) {
        String key = priceSetting.getAgencyId() + "-" + priceSetting.getHotelId();
        hotelAgencyPrices.remove(key);
    }

    public List<HotelAgencyPrice> getAllAgencyPrices() {
        return new ArrayList<>(hotelAgencyPrices.values());
    }
    
    public List<HotelAgencyPrice> findAgencyPricesByAgencyId(Long agencyId) {
        return hotelAgencyPrices.values().stream()
                .filter(p -> p.getAgencyId().equals(agencyId))
                .collect(Collectors.toList());
    }
    
    public List<HotelAgencyPrice> findAgencyPricesByHotelId(Long hotelId) {
        return hotelAgencyPrices.values().stream()
                .filter(p -> p.getHotelId().equals(hotelId))
                .collect(Collectors.toList());
    }
    
    public List<Reservation> findReservationsByAgencyId(Long agencyId) {
        return reservations.values().stream()
                .filter(r -> r.getAgencyId() != null && r.getAgencyId().equals(agencyId))
                .collect(Collectors.toList());
    }
    

    public List<Reservation> findReservationsByHotelId(Long hotelId) {
        return reservations.values().stream()
                .filter(r -> r.getHotelId().equals(hotelId))
                .collect(Collectors.toList());
    }
    
    public List<Reservation> findReservationsByRoomId(Long roomId) {
        return reservations.values().stream()
                .filter(r -> r.getId().equals(roomId))
                .collect(Collectors.toList());
    }
    
    public boolean updateReservationStatus(String reference, String status) {
        Reservation reservation = reservations.get(reference);
        if (reservation != null) {
            reservation.setStatus(status);
            return true;
        }
        return false;
    }
    
    public boolean deleteReservation(String reference) {
        return reservations.remove(reference) != null;
    }
    
    public List<Agency> findAllAgencies() {
        return new ArrayList<>(agencies.values());
    }
    
    public void saveAgency(Agency agency) {
        if (agency.getId() == null) {
            agency.setId(agencyIdCounter.incrementAndGet());
        }
        agencies.put(agency.getId(), agency);
    }
    
    public boolean deleteAgency(Long agencyId) {
        List<HotelAgencyPrice> agencyPrices = findAgencyPricesByAgencyId(agencyId);
        for (HotelAgencyPrice price : agencyPrices) {
            String key = price.getAgencyId() + "-" + price.getHotelId();
            hotelAgencyPrices.remove(key);
        }
        
        return agencies.remove(agencyId) != null;
    }
    
    public boolean isRoomAvailable(Long roomId, LocalDate start, LocalDate end) {
        return reservations.values().stream()
                .filter(res -> res.getId().equals(roomId))
                .noneMatch(res -> (start.isBefore(res.getCheckOutDate()) && end.isAfter(res.getCheckInDate())));
    }
    
    private boolean datesOverlap(LocalDate start1, LocalDate end1, 
                                LocalDate start2, LocalDate end2) {
        return !(end1.isBefore(start2) || start1.isAfter(end2));
    }
    
    public List<Reservation> findAllReservations() {
        return new ArrayList<>(reservations.values());
    }
    
    public boolean updateReservation(Reservation reservation) {
        if (reservation != null && reservation.getReference() != null) {
            reservations.put(reservation.getReference(), reservation);
            return true;
        }
        return false;
    }
    
}