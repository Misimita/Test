package org.example.project.config;

import org.example.project.dto.Role;
import org.example.project.dto.SeatStatus;
import org.example.project.model.*;
import org.example.project.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;
    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, LocationRepository locationRepository, RouteRepository routeRepository, BusRepository busRepository, TripRepository tripRepository, SeatRepository seatRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.routeRepository = routeRepository;
        this.busRepository = busRepository;
        this.tripRepository = tripRepository;
        this.seatRepository = seatRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
            seedLocations();
            seedRoutes();
            seedBuses();
            seedTrips();
            System.out.println("Dữ liệu mẫu được tạo đầy đủ.");
        }
    }

    private void seedUsers() {
        // Admin
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);

        // Staff
        User staff = new User();
        staff.setUsername("staff");
        staff.setPassword(passwordEncoder.encode("123456"));
        staff.setRole(Role.STAFF);
        userRepository.save(staff);

        // Passenger
        User passenger = new User();
        passenger.setUsername("passenger");
        passenger.setPassword(passwordEncoder.encode("123456"));
        passenger.setRole(Role.PASSENGER);
        userRepository.save(passenger);

        System.out.println("→ Đã tạo 3 tài khoản mẫu");
    }

    private void seedLocations() {
        String[] names = {"Hà Nội", "Hải Phòng", "Nam Định", "Thái Bình", "Thanh Hóa", "Ninh Bình"};
        for (String name : names) {
            Location loc = new Location();
            loc.setName(name);
            locationRepository.save(loc);
        }
    }

    private void seedRoutes() {
        Location hn = locationRepository.findAll().stream()
                .filter(l -> l.getName().equals("Hà Nội")).findFirst().orElse(null);
        Location hp = locationRepository.findAll().stream()
                .filter(l -> l.getName().equals("Hải Phòng")).findFirst().orElse(null);
        Location nd = locationRepository.findAll().stream()
                .filter(l -> l.getName().equals("Nam Định")).findFirst().orElse(null);

        Route r1 = new Route();
        r1.setFromLocation(hn);
        r1.setToLocation(hp);
        r1.setDistanceKm(120);
        routeRepository.save(r1);

        Route r2 = new Route();
        r2.setFromLocation(hn);
        r2.setToLocation(nd);
        r2.setDistanceKm(80);
        routeRepository.save(r2);
    }

    private void seedBuses() {
        if (busRepository.count() == 0) {
            Bus b1 = new Bus();
            b1.setLicensePlate("29B-123.45");
            b1.setBusType("Giường nằm");
            b1.setTotalSeats(40);
            b1.setBrand("Thành Bưởi");
            b1.setDriverName("Nguyễn Văn A");
            busRepository.save(b1);

            Bus b2 = new Bus();
            b2.setLicensePlate("30F-567.89");
            b2.setBusType("Limousine");
            b2.setTotalSeats(29);
            b2.setBrand("Mai Linh");
            b2.setDriverName("Trần Thị B");
            busRepository.save(b2);

            System.out.println("→ Đã seed 2 xe mẫu");
        }
    }

    private void seedTrips() {
        Route route = routeRepository.findAll().get(0);
        Bus bus = busRepository.findAll().get(0);

        Trip trip = new Trip();
        trip.setRoute(route);
        trip.setBus(bus);
        trip.setDepartureDate(LocalDate.now().plusDays(1));
        trip.setDepartureTime(LocalTime.of(7, 30));
        trip.setPrice(new BigDecimal("250000"));
        trip.setStatus("active");
        tripRepository.save(trip);

        // Tạo ghế cho chuyến xe
        for (int i = 1; i <= 40; i++) {
            Seat seat = new Seat();
            seat.setTrip(trip);
            seat.setSeatNumber("A" + i);
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }
}