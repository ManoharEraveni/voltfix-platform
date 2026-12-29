package com.voltfix.config;

import com.voltfix.entity.*;
import com.voltfix.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.EnumSet;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final BranchRepository branchRepository;
    private final RepairServiceRepository serviceRepository;
    private final HubServiceOfferingRepository offeringRepository;
    private final UserAccountRepository userAccountRepository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${voltfix.seed.admin-password:admin123}")
    private String adminPassword;

    @Value("${voltfix.seed.hub-password:hub123}")
    private String hubPassword;

    @Value("${voltfix.seed.mechanic-password:mech123}")
    private String mechanicPassword;

    public DataSeeder(BranchRepository branchRepository,
                      RepairServiceRepository serviceRepository,
                      HubServiceOfferingRepository offeringRepository,
                      UserAccountRepository userAccountRepository,
                      BookingRepository bookingRepository,
                      PasswordEncoder passwordEncoder) {
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.offeringRepository = offeringRepository;
        this.userAccountRepository = userAccountRepository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedBranches();
        seedHubVehicleTypes();
        seedServices();
        seedUsersAndHubLogins();
        seedSampleHubOfferings();
        initializeExistingHubServiceCatalogs();
        seedSampleBookings();
    }

    private void seedBranches() {
        if (branchRepository.count() > 0) return;

        List<Branch> branches = List.of(
                new Branch("HYD-MAD", "VoltFix Madhapur Hub", "Madhapur",
                        "Plot 42, 100 Feet Road, Near Cyber Towers, Madhapur, Hyderabad", "500081",
                        "+91 90001 11001", "919000111001", 17.4483, 78.3915, "8:00 AM - 9:00 PM", true),
                new Branch("HYD-KPH", "VoltFix Kukatpally Hub", "Kukatpally (KPHB)",
                        "Road No. 1, Phase 3, Near Forum Sujana Mall, KPHB, Hyderabad", "500072",
                        "+91 90001 11002", "919000111002", 17.4948, 78.3996, "8:00 AM - 9:00 PM", true),
                new Branch("HYD-BNJ", "VoltFix Banjara Hills Hub", "Banjara Hills",
                        "Road No. 12, Opposite KBR Park Gate, Banjara Hills, Hyderabad", "500034",
                        "+91 90001 11003", "919000111003", 17.4126, 78.4482, "8:30 AM - 8:30 PM", true),
                new Branch("HYD-SEC", "VoltFix Secunderabad Hub", "Secunderabad",
                        "Sardar Patel Road, Near Paradise Metro Station, Secunderabad", "500003",
                        "+91 90001 11004", "919000111004", 17.4399, 78.4983, "8:00 AM - 8:30 PM", true),
                new Branch("HYD-DSK", "VoltFix Dilsukhnagar Hub", "Dilsukhnagar",
                        "Main Road, Near Chaitanyapuri Metro Pillar 1528, Hyderabad", "500060",
                        "+91 90001 11005", "919000111005", 17.3688, 78.5247, "8:00 AM - 9:00 PM", true),
                new Branch("HYD-UPL", "VoltFix Uppal Hub", "Uppal",
                        "NH-163, Near Uppal Metro Station, Hyderabad", "500039",
                        "+91 90001 11006", "919000111006", 17.4018, 78.5602, "8:30 AM - 8:30 PM", true)
        );
        branchRepository.saveAll(branches);
    }

    private void seedHubVehicleTypes() {
        List<Branch> branches = branchRepository.findAll();
        if (branches.stream().anyMatch(branch -> !branch.getSupportedVehicleTypes().isEmpty())) return;
        for (Branch branch : branches) {
            Set<VehicleType> types = EnumSet.of(VehicleType.EV_SCOOTER, VehicleType.EV_BIKE,
                    VehicleType.EV_AUTO, VehicleType.EV_CAR);
            switch (branch.getCode()) {
                case "HYD-MAD" -> types.addAll(EnumSet.of(VehicleType.PETROL_SCOOTER,
                        VehicleType.PETROL_MOTORCYCLE, VehicleType.PETROL_CAR));
                case "HYD-KPH" -> types.addAll(EnumSet.of(VehicleType.PETROL_SCOOTER,
                        VehicleType.PETROL_MOTORCYCLE, VehicleType.PETROL_AUTO, VehicleType.PETROL_CAR,
                        VehicleType.DIESEL_MOTORCYCLE, VehicleType.DIESEL_CAR, VehicleType.CNG_AUTO, VehicleType.CNG_CAR));
                case "HYD-BNJ" -> types.addAll(EnumSet.of(VehicleType.PETROL_CAR,
                        VehicleType.DIESEL_CAR, VehicleType.CNG_CAR));
                case "HYD-SEC", "HYD-DSK" -> types.addAll(EnumSet.of(VehicleType.PETROL_SCOOTER,
                        VehicleType.PETROL_MOTORCYCLE, VehicleType.PETROL_AUTO, VehicleType.PETROL_CAR,
                        VehicleType.DIESEL_MOTORCYCLE, VehicleType.DIESEL_AUTO, VehicleType.DIESEL_CAR,
                        VehicleType.CNG_AUTO, VehicleType.CNG_CAR));
                case "HYD-UPL" -> types.addAll(EnumSet.of(VehicleType.PETROL_MOTORCYCLE,
                        VehicleType.PETROL_AUTO, VehicleType.DIESEL_CAR, VehicleType.CNG_AUTO));
                default -> { }
            }
            branch.setSupportedVehicleTypes(types);
            branchRepository.save(branch);
        }
    }

    private void seedServices() {
        if (serviceRepository.count() == 0) {

        List<RepairService> services = List.of(
                new RepairService("SCT-DIAG", "Full EV Diagnostics & Fault Scan",
                        "Complete battery health check, error code reading, wiring inspection, and controller test report.",
                        ServiceCategory.GENERAL_SERVICE, VehicleType.EV_SCOOTER, new BigDecimal("299"), 30, 15, true),
                new RepairService("SCT-BAT", "Battery Health & BMS Calibration",
                        "Cell voltage balancing, BMS reset, thermal sensor check, and SOC calibration for lithium-ion packs.",
                        ServiceCategory.BATTERY, VehicleType.EV_SCOOTER, new BigDecimal("799"), 60, 60, true),
                new RepairService("SCT-CHG", "Charger & Charging Port Repair",
                        "Fix slow charging, loose socket pins, flap lock issues, or DC-DC charger adapter fault.",
                        ServiceCategory.CHARGING, VehicleType.EV_SCOOTER, new BigDecimal("499"), 45, 45, true),
                new RepairService("SCT-MOT", "Hub Motor & Hall Sensor Service",
                        "Diagnosis and repair of motor jerking, hall sensor replacement, and waterproofing seal check.",
                        ServiceCategory.MOTOR_CONTROLLER, VehicleType.EV_SCOOTER, new BigDecimal("1199"), 90, 90, false),
                new RepairService("SCT-GEN", "Periodic EV Scooter Tune-Up",
                        "Belt tension check, brake pad inspection, software diagnostics, steering grease, and full safety check.",
                        ServiceCategory.GENERAL_SERVICE, VehicleType.EV_SCOOTER, new BigDecimal("549"), 50, 30, true),
                new RepairService("SCT-BRK", "Disc Brake Pads & Tyre Puncture Fix",
                        "Tubeless puncture seal, brake caliper cleaning, lever adjustment, and brake fluid top-up.",
                        ServiceCategory.BRAKES_TYRES, VehicleType.EV_SCOOTER, new BigDecimal("349"), 35, 30, true),
                new RepairService("SCT-EMG", "Dead EV Jump-Start & Roadside Assist",
                        "Emergency doorstep booster charge to reach nearest charging station or branch workshop.",
                        ServiceCategory.EMERGENCY, VehicleType.EV_SCOOTER, new BigDecimal("449"), 40, 7, true),

                new RepairService("BIK-DIAG", "EV Motorcycle Diagnostic Scan",
                        "Mid-drive motor telemetry, battery pack resistance test, and controller fault inspection.",
                        ServiceCategory.GENERAL_SERVICE, VehicleType.EV_BIKE, new BigDecimal("399"), 40, 15, true),
                new RepairService("BIK-CTRL", "Controller & Throttle Calibration",
                        "Throttle sensor testing, regen braking tuning, and MOSFET health evaluation.",
                        ServiceCategory.MOTOR_CONTROLLER, VehicleType.EV_BIKE, new BigDecimal("999"), 75, 60, true),
                new RepairService("BIK-BAT", "Battery Pack BMS Repair",
                        "Deep diagnostic and BMS protection circuit repair for EV motorcycles.",
                        ServiceCategory.BATTERY, VehicleType.EV_BIKE, new BigDecimal("1299"), 100, 90, false),

                new RepairService("AUT-BAT", "EV Auto Battery Bank Balancing",
                        "Full pack voltage check, terminal cleaning, lug replacement, and BMS tuning for 3-wheeler EVs.",
                        ServiceCategory.BATTERY, VehicleType.EV_AUTO, new BigDecimal("899"), 75, 45, true),
                new RepairService("AUT-CTRL", "3-Wheeler Controller & Wiring Fix",
                        "Fix pickup drop, reverse gear fault, wiring harness shorts, and contactor check.",
                        ServiceCategory.MOTOR_CONTROLLER, VehicleType.EV_AUTO, new BigDecimal("1149"), 90, 60, true),

                new RepairService("CAR-DIAG", "EV Car 12V & HV Health Checkup",
                        "12V auxiliary battery load test, OBD-II EV error scan, coolant level, and charging port check.",
                        ServiceCategory.GENERAL_SERVICE, VehicleType.EV_CAR, new BigDecimal("999"), 60, 30, true),
                new RepairService("CAR-EMG", "EV Car Dead 12V Battery Jump-Start",
                        "Emergency doorstep jump-start for locked/unresponsive EV cars caused by discharged 12V battery.",
                        ServiceCategory.EMERGENCY, VehicleType.EV_CAR, new BigDecimal("749"), 40, 15, true)
        );
        serviceRepository.saveAll(services);
        }
        for (VehicleType type : VehicleType.values()) {
            if (type.getPowerType() == VehiclePowerType.EV) continue;
            String code = "GEN-" + type.name() + "-CHECK";
            if (!serviceRepository.existsByCode(code)) {
                serviceRepository.save(new RepairService(code,
                        "General inspection & diagnostics — " + type.getDisplayName(),
                        "Initial inspection, safety checks, and fault diagnosis for " + type.getDisplayName() + ".",
                        ServiceCategory.GENERAL_SERVICE, type, new BigDecimal("499.00"), 45, 7, true));
            }
        }
    }

    private void seedUsersAndHubLogins() {
        // Super Admin
        if (!userAccountRepository.existsByEmailIgnoreCase("admin@voltfixhyd.in")) {
            userAccountRepository.save(new UserAccount(
                    "Manohar Owner", "admin@voltfixhyd.in", "9000100000",
                    passwordEncoder.encode(adminPassword), Role.ADMIN, "Platform Owner", null
            ));
        }

        // Dedicated login for EVERY SINGLE Hyderabad Hub (password: hub123)
        seedHubManager("HYD-MAD", "Madhapur Hub Manager", "madhapur@voltfixhyd.in", "9000111001");
        seedHubManager("HYD-KPH", "Kukatpally Hub Manager", "kukatpally@voltfixhyd.in", "9000111002");
        seedHubManager("HYD-BNJ", "Banjara Hills Hub Manager", "banjarahills@voltfixhyd.in", "9000111003");
        seedHubManager("HYD-SEC", "Secunderabad Hub Manager", "secunderabad@voltfixhyd.in", "9000111004");
        seedHubManager("HYD-DSK", "Dilsukhnagar Hub Manager", "dilsukhnagar@voltfixhyd.in", "9000111005");
        seedHubManager("HYD-UPL", "Uppal Hub Manager", "uppal@voltfixhyd.in", "9000111006");

        // Field Mechanics (password: mech123)
        seedMechanic("HYD-MAD", "Ramesh Reddy", "ramesh@voltfixhyd.in", "9000122001", "BMS & Lithium Battery Expert");
        seedMechanic("HYD-KPH", "Suresh Goud", "suresh@voltfixhyd.in", "9000122002", "Hub Motor & Controller Specialist");
        seedMechanic("HYD-BNJ", "Arjun Kumar", "arjun@voltfixhyd.in", "9000122003", "EV Car 12V & Diagnostics");
        seedMechanic("HYD-DSK", "Praveen Yadav", "praveen@voltfixhyd.in", "9000122004", "EV Auto & Emergency Roadside");
    }

    private void seedHubManager(String branchCode, String name, String email, String phone) {
        if (userAccountRepository.existsByEmailIgnoreCase(email)) return;
        branchRepository.findByCode(branchCode).ifPresent(branch ->
                userAccountRepository.save(new UserAccount(
                        name, email, phone,
                        passwordEncoder.encode(hubPassword), Role.HUB_MANAGER,
                        "Hub Manager - " + branch.getArea(), branch
                ))
        );
    }

    private void seedMechanic(String branchCode, String name, String email, String phone, String spec) {
        if (userAccountRepository.existsByEmailIgnoreCase(email)) return;
        branchRepository.findByCode(branchCode).ifPresent(branch ->
                userAccountRepository.save(new UserAccount(
                        name, email, phone,
                        passwordEncoder.encode(mechanicPassword), Role.MECHANIC, spec, branch
                ))
        );
    }

    private void seedSampleHubOfferings() {
        if (offeringRepository.count() > 0) return;

        // Example: Madhapur offers a slight discount on Diagnostics (₹249) to demonstrate per-hub pricing sync
        Branch madhapur = branchRepository.findByCode("HYD-MAD").orElse(null);
        RepairService sctDiag = serviceRepository.findByCode("SCT-DIAG").orElse(null);
        if (madhapur != null && sctDiag != null) {
            offeringRepository.save(new HubServiceOffering(madhapur, sctDiag, new BigDecimal("249.00"), true));
        }
    }

    /** Preserve the old default (all active services offered) for hubs that predate hub-level selection. */
    private void initializeExistingHubServiceCatalogs() {
        List<RepairService> services = serviceRepository.findByActiveTrueOrderByVehicleTypeAscCategoryAscBasePriceAsc();
        for (Branch branch : branchRepository.findAll()) {
            if (branch.isServiceCatalogInitialized()) continue;
            for (RepairService service : services) {
                if (offeringRepository.findByBranchIdAndServiceId(branch.getId(), service.getId()).isEmpty()) {
                    offeringRepository.save(new HubServiceOffering(branch, service, null, true));
                }
            }
            branch.setServiceCatalogInitialized(true);
            branchRepository.save(branch);
        }
    }

    private void seedSampleBookings() {
        if (bookingRepository.count() > 0) return;

        Branch madhapur = branchRepository.findByCode("HYD-MAD").orElse(null);
        Branch kukatpally = branchRepository.findByCode("HYD-KPH").orElse(null);
        UserAccount ramesh = userAccountRepository.findByEmailIgnoreCase("ramesh@voltfixhyd.in").orElse(null);
        RepairService sctDiag = serviceRepository.findByCode("SCT-DIAG").orElse(null);
        RepairService sctChg = serviceRepository.findByCode("SCT-CHG").orElse(null);
        RepairService sctBat = serviceRepository.findByCode("SCT-BAT").orElse(null);

        if (madhapur == null || kukatpally == null || sctDiag == null || sctChg == null || sctBat == null) return;

        Booking b1 = new Booking();
        b1.setBookingCode("VF-HYD-2026-1001");
        b1.setCustomerName("Kiran Varma");
        b1.setCustomerPhone("9848012345");
        b1.setCustomerEmail("kiran.varma@example.com");
        b1.setVehicleType(VehicleType.EV_SCOOTER);
        b1.setVehicleBrandModel("Ather 450X Gen 3");
        b1.setRegistrationNumber("TS09 EV 4421");
        b1.setServiceMode(ServiceMode.DOORSTEP);
        b1.setUrgencyLevel(UrgencyLevel.STANDARD);
        b1.setAreaName("HITEC City");
        b1.setAddressLine("Flat 304, Sai Residency, Mindspace Road");
        b1.setLandmark("Near Raheja IT Park");
        b1.setLatitude(17.4435);
        b1.setLongitude(78.3772);
        b1.setDistanceKm(new BigDecimal("2.1"));
        b1.setPreferredDate(LocalDate.now());
        b1.setPreferredSlot("10:00 AM - 12:00 PM");
        b1.setIssueNotes("Charging stops intermittently at 65%");
        b1.addItem(new BookingItem(sctDiag, new BigDecimal("249.00")));
        b1.addItem(new BookingItem(sctChg));
        b1.setServiceSubtotal(new BigDecimal("748.00"));
        b1.setDoorstepCharge(new BigDecimal("149.00"));
        b1.setExpressCharge(BigDecimal.ZERO);
        b1.setExtraPartsCharge(BigDecimal.ZERO);
        b1.setGstAmount(new BigDecimal("161.46"));
        b1.setTotalAmount(new BigDecimal("1058.46"));
        b1.setStatus(BookingStatus.EN_ROUTE);
        b1.setPaymentStatus(PaymentStatus.PENDING);
        b1.setBranch(madhapur);
        b1.setAssignedMechanic(ramesh);
        b1.setMechanicNotes("Carrying spare charging pin module and diagnostic tablet.");
        bookingRepository.save(b1);

        Booking b2 = new Booking();
        b2.setBookingCode("VF-HYD-2026-1002");
        b2.setCustomerName("Sneha Reddy");
        b2.setCustomerPhone("9866098765");
        b2.setVehicleType(VehicleType.EV_SCOOTER);
        b2.setVehicleBrandModel("Ola S1 Pro");
        b2.setRegistrationNumber("TS07 EV 8810");
        b2.setServiceMode(ServiceMode.BRANCH);
        b2.setUrgencyLevel(UrgencyLevel.STANDARD);
        b2.setAreaName("Kukatpally (KPHB)");
        b2.setAddressLine("Phase 5, KPHB Colony");
        b2.setDistanceKm(new BigDecimal("1.4"));
        b2.setPreferredDate(LocalDate.now().plusDays(1));
        b2.setPreferredSlot("02:00 PM - 04:00 PM");
        b2.setIssueNotes("Range dropped from 110 km to 75 km");
        b2.addItem(new BookingItem(sctBat));
        b2.setServiceSubtotal(new BigDecimal("799.00"));
        b2.setDoorstepCharge(BigDecimal.ZERO);
        b2.setExpressCharge(BigDecimal.ZERO);
        b2.setExtraPartsCharge(BigDecimal.ZERO);
        b2.setGstAmount(new BigDecimal("143.82"));
        b2.setTotalAmount(new BigDecimal("942.82"));
        b2.setStatus(BookingStatus.PENDING);
        b2.setPaymentStatus(PaymentStatus.PENDING);
        b2.setBranch(kukatpally);
        bookingRepository.save(b2);
    }
}
