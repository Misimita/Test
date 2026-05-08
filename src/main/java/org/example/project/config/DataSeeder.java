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
        System.out.println("🌱 Bắt đầu kiểm tra và seed dữ liệu Bus Ticket Pro...");

        seedUsers();
        seedLocations();
        seedRoutes();
        seedBuses();
        seedTripsAndSeats();

        System.out.println("✅ Seed dữ liệu hoàn tất!");
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            User admin = createUser("admin", "123456", Role.ADMIN);
            User staff = createUser("staff", "123456", Role.STAFF);
            User passenger = createUser("passenger", "123456", Role.PASSENGER);

            userRepository.saveAll(List.of(admin, staff, passenger));
            System.out.println("→ Đã tạo 3 tài khoản mẫu");
        } else {
            System.out.println("→ Users đã tồn tại → bỏ qua");
        }
    }

    private User createUser(String username, String password, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return user;
    }

    private void seedLocations() {
        if (locationRepository.count() == 0) {
            String[] names = {"Hà Nội", "Hải Phòng", "Nam Định", "Thái Bình", "Thanh Hóa", "Ninh Bình"};
            for (String name : names) {
                Location loc = new Location();
                loc.setName(name);
                locationRepository.save(loc);
            }
            System.out.println("→ Đã seed Locations");
        } else {
            System.out.println("→ Locations đã tồn tại → bỏ qua");
        }
    }

    private void seedRoutes() {
        if (routeRepository.count() == 0) {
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
            System.out.println("→ Đã seed Routes");
        } else {
            System.out.println("→ Routes đã tồn tại → bỏ qua");
        }
    }

    private void seedBuses() {
        if (busRepository.count() == 0) {
            Bus b1 = new Bus("29B-123.45", "Giường nằm", 40, "Thành Bưởi", "Nguyễn Văn A");
            Bus b2 = new Bus("30F-567.89", "Limousine", 29, "Mai Linh", "Trần Thị B");
            Bus b3 = new Bus("15A-999.99", "Ghế ngồi", 45, "Hoàng Long", "Lê Văn C");

            busRepository.saveAll(List.of(b1, b2, b3));
            System.out.println("→ Đã seed Buses");
        } else {
            System.out.println("→ Buses đã tồn tại → bỏ qua");
        }
    }

    private void seedTripsAndSeats() {
        // Chỉ seed Trip nếu chưa có dữ liệu (tránh ID tăng mỗi lần restart)
        if (tripRepository.count() > 0) {
            System.out.println("→ Trips đã tồn tại (" + tripRepository.count() + " chuyến) → bỏ qua seed Trip & Seat");
            return;
        }

        System.out.println("→ Bắt đầu seed Trips và Seats...");

        List<Route> routes = routeRepository.findAll();
        List<Bus> buses = busRepository.findAll();

        if (routes.isEmpty() || buses.isEmpty()) {
            System.out.println("⚠️ Chưa có Route hoặc Bus, bỏ qua seed Trip");
            return;
        }

        LocalDate tomorrow = LocalDate.now().plusDays(1);

        createTrip(routes.get(0), buses.get(0), tomorrow, LocalTime.of(7, 30), new BigDecimal("250000"));

        if (buses.size() > 1) {
            createTrip(routes.get(0), buses.get(1), tomorrow, LocalTime.of(14, 0), new BigDecimal("320000"));
        }

        if (routes.size() > 1 && buses.size() > 2) {
            createTrip(routes.get(1), buses.get(2), tomorrow, LocalTime.of(9, 0), new BigDecimal("180000"));
        }

        System.out.println("✅ Đã seed Trips và Seats thành công!");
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

        // Tạo ghế cho chuyến xe
        for (int i = 1; i <= bus.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setTrip(trip);
            seat.setSeatNumber("A" + String.format("%02d", i));
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }

        System.out.println(" → Đã tạo chuyến " + trip.getId() + " với " + bus.getTotalSeats() + " ghế");
    }
}