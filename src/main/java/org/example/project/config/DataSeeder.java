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

    public DataSeeder(UserRepository userRepository,
                      LocationRepository locationRepository,
                      RouteRepository routeRepository,
                      BusRepository busRepository,
                      TripRepository tripRepository,
                      SeatRepository seatRepository,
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
        seedUsers();
        seedLocations();
        seedRoutes();
        seedBuses();
        seedTripsAndSeats();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        User admin = createUser("admin", "123456", Role.ADMIN);
        User staff = createUser("staff", "123456", Role.STAFF);
        User passenger = createUser("passenger", "123456", Role.PASSENGER);

        userRepository.saveAll(List.of(admin, staff, passenger));
    }

    private User createUser(String username, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return user;
    }

    private void seedLocations() {
        if (locationRepository.count() > 0) return;

        String[] names = {"Hà Nội", "Hải Phòng", "Nam Định", "Thái Bình", "Thanh Hóa", "Ninh Bình"};
        for (String name : names) {
            Location loc = new Location();
            loc.setName(name);
            locationRepository.save(loc);
        }
    }

    private void seedRoutes() {
        if (routeRepository.count() > 0) return;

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
        if (busRepository.count() > 0) return;

        Bus b1 = new Bus("29B-123.45", "Giường nằm", 40, "Thành Bưởi", "Nguyễn Văn A");
        Bus b2 = new Bus("30F-567.89", "Limousine", 29, "Mai Linh", "Trần Thị B");
        Bus b3 = new Bus("15A-999.99", "Ghế ngồi", 45, "Hoàng Long", "Lê Văn C");

        busRepository.saveAll(List.of(b1, b2, b3));
    }

    private void seedTripsAndSeats() {
        // Nếu đã có trip thì bỏ qua (tránh seed lại mỗi lần restart)
        if (tripRepository.count() > 0) {
            return;
        }

        List<Route> routes = routeRepository.findAll();
        List<Bus> buses = busRepository.findAll();

        if (routes.isEmpty() || buses.isEmpty()) return;

        LocalDate startDate = LocalDate.now().plusDays(1); // Bắt đầu từ ngày mai

        // Tạo chuyến cho 3 ngày liên tiếp
        for (int i = 0; i < 3; i++) {
            LocalDate tripDate = startDate.plusDays(i);

            createTrip(routes.get(0), buses.get(0), tripDate, LocalTime.of(7, 30), new BigDecimal("250000"));
            createTrip(routes.get(0), buses.get(1), tripDate, LocalTime.of(14, 0), new BigDecimal("320000"));

            if (routes.size() > 1 && buses.size() > 2) {
                createTrip(routes.get(1), buses.get(2), tripDate, LocalTime.of(9, 0), new BigDecimal("180000"));
            }
        }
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

        for (int i = 1; i <= bus.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setTrip(trip);
            seat.setSeatNumber("A" + String.format("%02d", i));
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }
}