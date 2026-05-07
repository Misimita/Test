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
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final RouteRepository routeRepository;
    private final BusRepository busRepository;
    private final TripRepository tripRepository;
    private final SeatRepository seatRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, LocationRepository locationRepository,
                      RouteRepository routeRepository, BusRepository busRepository,
                      TripRepository tripRepository, SeatRepository seatRepository,
                      PasswordEncoder passwordEncoder) {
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
        if (userRepository.count() > 0) {
            System.out.println("✅ Dữ liệu đã tồn tại, bỏ qua DataSeeder.");
            return;
        }

        System.out.println("🌱 Bắt đầu seed dữ liệu cho Bus Ticket Pro...");

        seedUsers();
        seedLocations();
        seedRoutes();
        seedBuses();
        seedTripsAndSeats();

        System.out.println("✅ Seed dữ liệu hoàn tất!");
    }

    private void seedUsers() {
        User admin = createUser("admin", "123456", Role.ADMIN);
        User staff = createUser("staff", "123456", Role.STAFF);
        User passenger = createUser("passenger", "123456", Role.PASSENGER);

        userRepository.saveAll(List.of(admin, staff, passenger));
        System.out.println("→ Đã tạo 3 tài khoản mẫu");
    }

    private User createUser(String username, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return user;
    }

    private void seedLocations() {
        String[] locations = {"Hà Nội", "Hải Phòng", "Nam Định", "Thái Bình", "Thanh Hóa", "Ninh Bình"};
        for (String name : locations) {
            Location loc = new Location();
            loc.setName(name);
            locationRepository.save(loc);
        }
    }

    private void seedRoutes() {
        List<Location> locations = locationRepository.findAll();
        Location hn = locations.stream().filter(l -> l.getName().equals("Hà Nội")).findFirst().orElseThrow();
        Location hp = locations.stream().filter(l -> l.getName().equals("Hải Phòng")).findFirst().orElseThrow();
        Location nd = locations.stream().filter(l -> l.getName().equals("Nam Định")).findFirst().orElseThrow();
        Location tb = locations.stream().filter(l -> l.getName().equals("Thái Bình")).findFirst().orElseThrow();

        Route r1 = new Route(hn, hp, 120);
        Route r2 = new Route(hn, nd, 85);
        Route r3 = new Route(nd, hp, 140);
        Route r4 = new Route(hn, tb, 95);

        routeRepository.saveAll(List.of(r1, r2, r3, r4));
    }

    private void seedBuses() {
        Bus b1 = new Bus("29B-123.45", "Giường nằm", 40, "Thành Bưởi", "Nguyễn Văn A");
        Bus b2 = new Bus("30F-567.89", "Limousine", 29, "Mai Linh", "Trần Thị B");
        Bus b3 = new Bus("15A-999.99", "Ghế ngồi", 45, "Hoàng Long", "Lê Văn C");

        busRepository.saveAll(List.of(b1, b2, b3));
    }

    private void seedTripsAndSeats() {
        List<Route> routes = routeRepository.findAll();
        List<Bus> buses = busRepository.findAll();

        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // Tạo một số chuyến xe
        createTrip(routes.get(0), buses.get(0), tomorrow, LocalTime.of(7, 30), new BigDecimal("250000"));
        createTrip(routes.get(0), buses.get(1), tomorrow, LocalTime.of(14, 0), new BigDecimal("320000"));
        createTrip(routes.get(1), buses.get(2), tomorrow, LocalTime.of(9, 0), new BigDecimal("180000"));
        createTrip(routes.get(2), buses.get(0), tomorrow.plusDays(1), LocalTime.of(6, 30), new BigDecimal("280000"));

        System.out.println("→ Đã tạo trips và ghế ngồi");
    }

    private void createTrip(Route route, Bus bus, LocalDate date, LocalTime time, BigDecimal price) {
        Trip trip = new Trip();
        trip.setRoute(route);
        trip.setBus(bus);
        trip.setDepartureDate(date);
        trip.setDepartureTime(time);
        trip.setPrice(price);
        trip.setStatus("active");
        tripRepository.save(trip);

        // Tạo ghế cho chuyến
        for (int i = 1; i <= bus.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setTrip(trip);
            seat.setSeatNumber("A" + String.format("%02d", i));
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }
}