package com.superstore.inventory.config;

import com.superstore.inventory.model.Customer;
import com.superstore.inventory.model.GaragePartner;
import com.superstore.inventory.model.RepairOrder;
import com.superstore.inventory.model.RepairStatus;
import com.superstore.inventory.model.Role;
import com.superstore.inventory.model.SalePaymentMode;
import com.superstore.inventory.model.Vehicle;
import com.superstore.inventory.model.VehicleSale;
import com.superstore.inventory.model.VehicleStatus;
import com.superstore.inventory.repository.CustomerRepository;
import com.superstore.inventory.repository.GaragePartnerRepository;
import com.superstore.inventory.repository.RepairOrderRepository;
import com.superstore.inventory.repository.UserRepository;
import com.superstore.inventory.repository.VehicleRepository;
import com.superstore.inventory.repository.VehicleSaleRepository;
import com.superstore.inventory.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
public class DealershipDataInitializer {

    @Bean
    CommandLineRunner seedDealership(UserRepository userRepository,
                                     UserService userService,
                                     CustomerRepository customerRepository,
                                     GaragePartnerRepository garagePartnerRepository,
                                     VehicleRepository vehicleRepository,
                                     RepairOrderRepository repairOrderRepository,
                                     VehicleSaleRepository vehicleSaleRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userService.createUser("admin", "Admin@123", Role.ADMIN);
                userService.createUser("manager", "Manager@123", Role.MANAGER);
                userService.createUser("staff", "Staff@123", Role.STAFF);
            }

            if (garagePartnerRepository.count() == 0) {
                garagePartnerRepository.saveAll(List.of(
                    garage("Prime Motors Service Hub", "555-4101", "Elena Morris", "44 Service Parkway", "Inspection, diagnostics, dispatch preparation"),
                    garage("Signature Auto Garage", "555-4102", "Noah Bennett", "18 Industrial Drive", "Body work, paint, showroom restoration"),
                    garage("Elite CP/SP Works", "555-4103", "Amelia Price", "92 Technical Estate", "CP and SP maintenance costing, premium repairs")
                ));
            }

            if (customerRepository.count() == 0) {
                customerRepository.saveAll(List.of(
                    customer("CUS-V-1001", "Daniel Shah", "555-5201", "daniel.shah@example.com", "42 Riverside Ave", "D987654", "Toyota", "Fortuner", "Corporate buyer from Kathmandu"),
                    customer("CUS-V-1002", "Mia Turner", "555-5202", "mia.turner@example.com", "11 Lakeview Street", "M456233", "Honda", "CR-V", "Finance pre-approved"),
                    customer("CUS-V-1003", "Arjun Bista", "555-5203", "arjun.bista@example.com", "77 Green Mile", "A123778", "Hyundai", "Tucson", "Requests ADAS and warranty review"),
                    customer("CUS-V-1004", "Sophia Lewis", "555-5204", "sophia.lewis@example.com", "8 King Plaza", "S887123", "Mercedes-Benz", "C-Class", "Luxury segment repeat customer")
                ));
            }

            List<GaragePartner> garages = garagePartnerRepository.findAll();
            Map<String, Vehicle> existingVehicles = vehicleRepository.findAll().stream()
                .collect(Collectors.toMap(Vehicle::getStockNumber, Function.identity(), (left, right) -> left));

            List<Vehicle> seededVehicles = List.of(
                vehicle("STK-1001", "JTDKB20U793512001", 2024, "Toyota", "Fortuner", "GR-S", "SUV", "Pearl White", "Diesel", "Automatic", "4WD", "2.8L Turbo Diesel", 1200, "46000", "52500", "/images/showroom/suv.svg", "7 seats, surround view, adaptive cruise", "Premium 7-seat SUV with leather interior, panoramic camera, adaptive cruise, wireless charging, off-road assist, power tailgate.", "5 years showroom warranty", garages.get(0), VehicleStatus.AVAILABLE),
                vehicle("STK-1002", "2HKRW2H92RH112002", 2024, "Honda", "CR-V", "Touring", "SUV", "Meteorite Gray", "Hybrid", "CVT", "AWD", "2.0L Hybrid", 900, "38500", "44900", "/images/showroom/suv.svg", "Hybrid efficiency, Honda Sensing, panoramic roof", "Efficient premium family SUV with Honda Sensing safety suite, panoramic roof, wireless Apple CarPlay, and low operating cost.", "3 years service package", garages.get(0), VehicleStatus.AVAILABLE),
                vehicle("STK-1003", "KM8JCCDE2RU312003", 2025, "Hyundai", "Tucson", "N Line", "SUV", "Deep Sea Blue", "Petrol", "Automatic", "AWD", "1.6L Turbo", 500, "33200", "38900", "/images/showroom/suv.svg", "Sport package, 360 camera, ventilated seats", "Sport-focused Tucson with 360 camera, ventilated seats, digital cockpit, lane keep assist, and premium N Line trim.", "Factory service support included", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1004", "W1KAF4HB7RR212004", 2024, "Mercedes-Benz", "C-Class", "C300 AMG Line", "Sedan", "Obsidian Black", "Petrol", "9-Speed Auto", "RWD", "2.0L Turbo", 300, "46500", "59900", "/images/showroom/luxury.svg", "AMG styling, Burmester audio, digital lights", "Executive sedan with AMG line body styling, Burmester sound, ambient lighting, digital light assist, and premium driver aids.", "Luxury concierge warranty", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1005", "5NMS5DAJ1PH412005", 2023, "Hyundai", "Santa Fe", "Calligraphy", "SUV", "Titan Gray", "Diesel", "Automatic", "AWD", "2.2L Diesel", 4800, "35200", "41800", "/images/showroom/suv.svg", "Captain seats, blind-view monitor, HUD", "Well-equipped SUV with captain seats, blind-view monitor, HUD, memory seats, and premium family comfort.", "Certified pre-owned warranty", garages.get(2), VehicleStatus.IN_REPAIR),
                vehicle("STK-1006", "1G1ZD5ST3PF512006", 2023, "Chevrolet", "Malibu", "Premier", "Sedan", "Summit White", "Petrol", "Automatic", "FWD", "1.5L Turbo", 7800, "21600", "26900", "/images/showroom/sedan.svg", "BOSE audio, leather seating, lane assist", "Business sedan with leather seating, lane assist, premium infotainment, and easy ownership economics.", "Dealer-backed service plan", garages.get(2), VehicleStatus.READY_FOR_DISPATCH),
                vehicle("STK-1007", "SALWA2EU8RA612007", 2024, "Land Rover", "Defender 110", "X-Dynamic SE", "SUV", "Pangea Green", "Petrol", "Automatic", "AWD", "3.0L Mild Hybrid", 1600, "69000", "84500", "/images/showroom/luxury.svg", "Terrain response, air suspension, camera suite", "Iconic luxury SUV with terrain response, air suspension, camera suite, and premium expedition finish.", "Premium ownership package", garages.get(0), VehicleStatus.AVAILABLE),
                vehicle("STK-1008", "JTMBFREV5PJ712008", 2023, "Toyota", "RAV4", "Adventure", "SUV", "Crimson Red", "Hybrid", "CVT", "AWD", "2.5L Hybrid", 6200, "29500", "35900", "/images/showroom/suv.svg", "Hybrid AWD, rugged exterior, wireless charging", "Strong-selling hybrid crossover with rugged adventure package, AWD confidence, and smart daily efficiency.", "Hybrid battery assurance", garages.get(0), VehicleStatus.SOLD),
                vehicle("STK-1009", "1FMJU1M88REA12009", 2025, "Ford", "Everest", "Titanium", "SUV", "Arctic White", "Diesel", "Automatic", "4WD", "2.0L Bi-Turbo Diesel", 150, "41200", "48900", "/images/showroom/suv.svg", "Panoramic roof, 12-inch sync, active park assist", "Large premium SUV with advanced towing tech, connected cockpit, soft-touch cabin trim, and high family comfort.", "5 years roadside and warranty", garages.get(0), VehicleStatus.AVAILABLE),
                vehicle("STK-1010", "JHMZE2H76RS012010", 2024, "Honda", "Accord", "e:HEV Touring", "Sedan", "Platinum Silver", "Hybrid", "E-CVT", "FWD", "2.0L Hybrid", 220, "31800", "37900", "/images/showroom/sedan.svg", "Hybrid executive sedan, HUD, Bose audio", "Elegant hybrid sedan with executive rear space, ADAS bundle, HUD, memory seats, and premium infotainment.", "Hybrid and electronics cover included", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1011", "KNDPY3AF8P7121011", 2024, "Kia", "Sportage", "X-Line AWD", "SUV", "Jungle Green", "Petrol", "Automatic", "AWD", "1.6L Turbo", 640, "28100", "34400", "/images/showroom/suv.svg", "Dual display, panoramic sunroof, AWD modes", "Modern crossover with premium cabin layout, dual panoramic displays, AWD terrain modes, and upscale design.", "Factory warranty plus service voucher", garages.get(2), VehicleStatus.AVAILABLE),
                vehicle("STK-1012", "JM3KFBEY1R0412012", 2025, "Mazda", "CX-5", "Signature", "SUV", "Soul Red Crystal", "Petrol", "Automatic", "AWD", "2.5L Turbo", 90, "33600", "40200", "/images/showroom/suv.svg", "Nappa leather, Bose, traffic jam assist", "Refined SUV with premium Nappa interior, Bose audio, traffic jam assist, and polished road manners.", "Premium care maintenance plan", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1013", "1C4HJXEG2RW712013", 2024, "Jeep", "Wrangler Unlimited", "Sahara", "SUV", "Granite Crystal", "Petrol", "Automatic", "4WD", "3.6L V6", 1100, "42900", "50800", "/images/showroom/suv.svg", "Removable roof, off-road pages, alpine audio", "Adventure-focused SUV with removable roof panels, off-road telemetry, rugged cabin finishes, and strong resale appeal.", "Adventure warranty bundle", garages.get(0), VehicleStatus.AVAILABLE),
                vehicle("STK-1014", "WAUFACF53RA112014", 2024, "Audi", "A6", "45 TFSI Quattro", "Sedan", "Mythos Black", "Petrol", "S Tronic", "AWD", "2.0L Turbo", 380, "47200", "56800", "/images/showroom/luxury.svg", "Virtual cockpit, matrix lights, quattro AWD", "Executive luxury sedan with understated cabin luxury, matrix LED technology, and quattro confidence.", "Audi care and warranty included", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1015", "5XYK6CAF6RG212015", 2025, "Kia", "Sorento", "SX Prestige", "SUV", "Glacial White", "Hybrid", "Automatic", "AWD", "1.6L Turbo Hybrid", 180, "36400", "43200", "/images/showroom/suv.svg", "Third row, 360 camera, premium quilted leather", "Three-row hybrid SUV with family practicality, premium finish, surround cameras, and strong efficiency.", "Family care warranty pack", garages.get(2), VehicleStatus.AVAILABLE),
                vehicle("STK-1016", "KL79MUSL7RB312016", 2024, "Chevrolet", "Trailblazer", "RS", "SUV", "Nitro Yellow", "Petrol", "Automatic", "FWD", "1.3L Turbo", 740, "22400", "27950", "/images/showroom/suv.svg", "Sport design, contrast roof, wireless tech", "Compact crossover with sporty trim, contrast roof, modern wireless tech, and nimble urban footprint.", "Dealer-backed compact SUV cover", garages.get(2), VehicleStatus.AVAILABLE),
                vehicle("STK-1017", "JN8BT3DD4RW412017", 2024, "Nissan", "X-Trail", "Ti-L", "SUV", "Champagne Silver", "Hybrid", "Automatic", "AWD", "1.5L VC-Turbo e-Power", 260, "34800", "41600", "/images/showroom/suv.svg", "e-Power drive, quilted leather, adaptive cruise", "Comfort-oriented SUV with e-Power drivetrain, premium seating, low-noise ride, and full family tech suite.", "Nissan premium service plan", garages.get(0), VehicleStatus.AVAILABLE),
                vehicle("STK-1018", "VF1RFB004RA512018", 2025, "Renault", "Koleos", "Initiale Paris", "SUV", "Universal White", "Petrol", "X-Tronic", "AWD", "2.5L Petrol", 130, "28600", "34950", "/images/showroom/suv.svg", "Bose sound, quilted seats, panoramic roof", "Stylish European SUV with premium trim, Bose sound, panoramic glass roof, and generous cabin packaging.", "European care package", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1019", "LSJW74C98RS612019", 2024, "MG", "HS", "Essence", "SUV", "York White", "Petrol", "DCT", "FWD", "1.5L Turbo", 400, "19800", "24800", "/images/showroom/suv.svg", "Large screen, 360 camera, panoramic sunroof", "Value-focused SUV with high spec count, panoramic roof, large touchscreen, and strong showroom appeal.", "Extended powertrain warranty", garages.get(2), VehicleStatus.AVAILABLE),
                vehicle("STK-1020", "WBA53BH06RCH12020", 2024, "BMW", "520i", "M Sport", "Sedan", "Mineral White", "Petrol", "8-Speed Auto", "RWD", "2.0L Turbo", 310, "49800", "60400", "/images/showroom/luxury.svg", "M Sport pack, adaptive LED, curved display", "Premium business sedan with curved display, M Sport trim, advanced drive assists, and refined cabin quality.", "BMW service inclusive", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1021", "KNANE81APRA812021", 2025, "Kia", "Carnival", "Limousine Plus", "MPV", "Aurora Black", "Diesel", "Automatic", "FWD", "2.2L Diesel", 120, "39200", "46800", "/images/showroom/suv.svg", "Lounge seats, dual sunroof, rear entertainment", "Premium people mover with lounge seating, rear entertainment readiness, premium trim, and executive shuttle appeal.", "Limousine care package", garages.get(2), VehicleStatus.AVAILABLE),
                vehicle("STK-1022", "WA1LAAF70RD912022", 2024, "Audi", "Q7", "55 TFSI Quattro", "SUV", "Navarra Blue", "Petrol", "Tiptronic", "AWD", "3.0L Turbo", 460, "61200", "73800", "/images/showroom/luxury.svg", "Seven seats, air suspension, audi virtual cockpit", "Large luxury SUV with seven seats, air suspension, premium lighting, and flagship family comfort.", "Audi elite ownership plan", garages.get(1), VehicleStatus.AVAILABLE),
                vehicle("STK-1023", "KMHJC81EVRU012023", 2025, "Hyundai", "Ioniq 5", "Limited AWD", "Crossover", "Digital Teal", "Electric", "Single Speed", "AWD", "Dual Motor EV", 80, "41800", "49900", "/images/showroom/luxury.svg", "Fast charging, V2L, panoramic vision roof", "Award-winning electric crossover with ultra-fast charging, V2L capability, lounge interior, and standout showroom design.", "EV battery and charger support", garages.get(0), VehicleStatus.AVAILABLE)
            );

            seededVehicles.forEach(vehicle -> {
                if (!existingVehicles.containsKey(vehicle.getStockNumber())) {
                    vehicleRepository.save(vehicle);
                }
            });

            if (repairOrderRepository.count() == 0) {
                Vehicle santaFe = vehicleRepository.findAll().stream().filter(v -> "STK-1005".equals(v.getStockNumber())).findFirst().orElseThrow();
                GaragePartner garage = garagePartnerRepository.findAll().get(2);
                repairOrderRepository.save(repair("RO-SEED-1001", santaFe, garage, "Front bumper alignment and premium interior trim inspection", "Garage inspection found bumper bracket replacement, paint correction, and dashboard trim recalibration required.", LocalDateTime.now().minusDays(4), LocalDateTime.now().plusDays(3), null, "850", "1250", "2100", RepairStatus.UNDER_REPAIR));
            }

            if (vehicleSaleRepository.count() == 0) {
                Vehicle vehicle = vehicleRepository.findAll().stream().filter(v -> "STK-1008".equals(v.getStockNumber())).findFirst().orElseThrow();
                Customer customer = customerRepository.findAll().get(0);
                vehicleSaleRepository.save(sale("DSP-SEED-1001", vehicle, customer, LocalDateTime.now().minusDays(6), "35900", "1200", "5200", SalePaymentMode.FULL_PAYMENT, true, false, null, "35900", "Aaryan Sales", "Ownership transferred and dispatch slip issued"));
            }

            vehicleSaleRepository.findAll().forEach(existingSale -> {
                if (existingSale.getProfitAmount() != null && existingSale.getProfitAmount().compareTo(BigDecimal.ZERO) < 0) {
                    existingSale.setProfitAmount(existingSale.getProfitAmount().abs());
                    vehicleSaleRepository.save(existingSale);
                }
            });
        };
    }

    private GaragePartner garage(String name, String phone, String contact, String address, String specialties) {
        GaragePartner garagePartner = new GaragePartner();
        garagePartner.setName(name);
        garagePartner.setContactPhone(phone);
        garagePartner.setContactPerson(contact);
        garagePartner.setAddress(address);
        garagePartner.setSpecialties(specialties);
        return garagePartner;
    }

    private Customer customer(String code, String name, String phone, String email, String address, String license, String preferredMake, String preferredModel, String notes) {
        Customer customer = new Customer();
        customer.setCustomerCode(code);
        customer.setName(name);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setAddress(address);
        customer.setDriverLicenseNumber(license);
        customer.setPreferredMake(preferredMake);
        customer.setPreferredModel(preferredModel);
        customer.setNotes(notes);
        customer.setActive(true);
        customer.setLoyaltyPoints(0);
        return customer;
    }

    private Vehicle vehicle(String stock, String vin, int year, String make, String model, String trim, String bodyType, String color,
                            String fuelType, String transmission, String drivetrain, String engine, int mileage,
                            String acquisition, String showroomPrice, String imageUrl, String summary, String detail,
                            String warranty, GaragePartner garage, VehicleStatus status) {
        Vehicle vehicle = new Vehicle();
        vehicle.setStockNumber(stock);
        vehicle.setVin(vin);
        vehicle.setYear(year);
        vehicle.setMake(make);
        vehicle.setModel(model);
        vehicle.setTrimLevel(trim);
        vehicle.setBodyType(bodyType);
        vehicle.setColor(color);
        vehicle.setFuelType(fuelType);
        vehicle.setTransmission(transmission);
        vehicle.setDrivetrain(drivetrain);
        vehicle.setEngine(engine);
        vehicle.setMileage(mileage);
        vehicle.setAcquisitionCost(new BigDecimal(acquisition));
        vehicle.setShowroomPrice(new BigDecimal(showroomPrice));
        vehicle.setImageUrl(imageUrl);
        vehicle.setFeaturesSummary(summary);
        vehicle.setFeaturesDetail(detail);
        vehicle.setWarrantyNotes(warranty);
        vehicle.setPreferredGarage(garage);
        vehicle.setStatus(status);
        return vehicle;
    }

    private RepairOrder repair(String code, Vehicle vehicle, GaragePartner garagePartner, String issue, String inspection,
                               LocalDateTime sentAt, LocalDateTime expectedReturnAt, LocalDateTime returnedAt,
                               String cpCost, String spCost, String total, RepairStatus status) {
        RepairOrder order = new RepairOrder();
        order.setRepairCode(code);
        order.setVehicle(vehicle);
        order.setGaragePartner(garagePartner);
        order.setIssueReported(issue);
        order.setInspectionResults(inspection);
        order.setSentToGarageAt(sentAt);
        order.setExpectedReturnAt(expectedReturnAt);
        order.setReturnedToShowroomAt(returnedAt);
        order.setCpMaintenanceCost(new BigDecimal(cpCost));
        order.setSpMaintenanceCost(new BigDecimal(spCost));
        order.setTotalRepairCost(new BigDecimal(total));
        order.setStatus(status);
        return order;
    }

    private VehicleSale sale(String dispatchNo, Vehicle vehicle, Customer customer, LocalDateTime soldAt, String saleAmount,
                             String maintenanceCost, String profit, SalePaymentMode paymentMode, boolean paidInFull,
                             boolean paperworkPending, String financeProvider, String financedAmount,
                             String salesExecutive, String remarks) {
        VehicleSale sale = new VehicleSale();
        sale.setDispatchSlipNumber(dispatchNo);
        sale.setVehicle(vehicle);
        sale.setCustomer(customer);
        sale.setSoldAt(soldAt);
        sale.setSaleAmount(new BigDecimal(saleAmount));
        sale.setMaintenanceCost(new BigDecimal(maintenanceCost));
        sale.setProfitAmount(new BigDecimal(profit).abs());
        sale.setPaymentMode(paymentMode);
        sale.setPaidInFull(paidInFull);
        sale.setOwnershipPaperworkPending(paperworkPending);
        sale.setFinanceProvider(financeProvider);
        sale.setDownPayment(new BigDecimal(saleAmount));
        sale.setFinancedAmount(new BigDecimal(financedAmount));
        sale.setSalesExecutive(salesExecutive);
        sale.setRemarks(remarks);
        return sale;
    }
}
