package com.superstore.inventory.controller;

import com.superstore.inventory.dto.CustomerForm;
import com.superstore.inventory.dto.ImageUploadSession;
import com.superstore.inventory.dto.RepairOrderForm;
import com.superstore.inventory.dto.VehicleForm;
import com.superstore.inventory.dto.VehicleSaleForm;
import com.superstore.inventory.model.RepairStatus;
import com.superstore.inventory.model.SalePaymentMode;
import com.superstore.inventory.model.VehicleStatus;
import com.superstore.inventory.service.DealershipCustomerService;
import com.superstore.inventory.service.DealershipReportService;
import com.superstore.inventory.service.GaragePartnerService;
import com.superstore.inventory.service.ImageUploadSessionService;
import com.superstore.inventory.service.RepairOrderService;
import com.superstore.inventory.service.VehicleCatalogService;
import com.superstore.inventory.service.VehicleSalesService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping
public class DealershipViewController {

    private final DealershipReportService dealershipReportService;
    private final VehicleCatalogService vehicleCatalogService;
    private final GaragePartnerService garagePartnerService;
    private final RepairOrderService repairOrderService;
    private final VehicleSalesService vehicleSalesService;
    private final DealershipCustomerService dealershipCustomerService;
    private final ImageUploadSessionService imageUploadSessionService;

    public DealershipViewController(DealershipReportService dealershipReportService,
                                    VehicleCatalogService vehicleCatalogService,
                                    GaragePartnerService garagePartnerService,
                                    RepairOrderService repairOrderService,
                                    VehicleSalesService vehicleSalesService,
                                    DealershipCustomerService dealershipCustomerService,
                                    ImageUploadSessionService imageUploadSessionService) {
        this.dealershipReportService = dealershipReportService;
        this.vehicleCatalogService = vehicleCatalogService;
        this.garagePartnerService = garagePartnerService;
        this.repairOrderService = repairOrderService;
        this.vehicleSalesService = vehicleSalesService;
        this.dealershipCustomerService = dealershipCustomerService;
        this.imageUploadSessionService = imageUploadSessionService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("summary", dealershipReportService.getDashboardSummary());
        model.addAttribute("featuredVehicles", dealershipReportService.getDisplayVehicles());
        model.addAttribute("recentRepairs", repairOrderService.findRecent());
        model.addAttribute("recentSales", vehicleSalesService.findRecent());
        model.addAttribute("topModels", dealershipReportService.getReportSummary().topModels());
        return "dashboard-real";
    }

    @GetMapping("/vehicles")
    public String vehicles(@RequestParam(required = false) String q, HttpServletRequest request, Model model) {
        model.addAttribute("vehicles", vehicleCatalogService.findAll(q));
        model.addAttribute("garages", garagePartnerService.findAll());
        model.addAttribute("vehicleStatuses", VehicleStatus.values());
        model.addAttribute("vehicleForm", defaultVehicleForm());
        model.addAttribute("imageUploadSession", imageUploadSessionService.createSession(request.getScheme(), request.getServerName(), request.getServerPort()));
        model.addAttribute("query", q == null ? "" : q);
        return "products-real";
    }

    @PostMapping("/vehicles")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String createVehicle(@Valid @ModelAttribute("vehicleForm") VehicleForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("vehicles", vehicleCatalogService.findAll(null));
            model.addAttribute("garages", garagePartnerService.findAll());
            model.addAttribute("vehicleStatuses", VehicleStatus.values());
            model.addAttribute("query", "");
            model.addAttribute("imageUploadSession", null);
            return "products-real";
        }
        vehicleCatalogService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Vehicle listed successfully.");
        return "redirect:/vehicles";
    }

    @GetMapping("/vehicles/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editVehicle(@PathVariable Long id, Model model) {
        var vehicle = vehicleCatalogService.getById(id);
        model.addAttribute("vehicle", vehicle);
        model.addAttribute("garages", garagePartnerService.findAll());
        model.addAttribute("vehicleStatuses", VehicleStatus.values());
        model.addAttribute("vehicleForm", new VehicleForm(
            vehicle.getStockNumber(),
            vehicle.getVin(),
            vehicle.getYear(),
            vehicle.getMake(),
            vehicle.getModel(),
            vehicle.getTrimLevel(),
            vehicle.getBodyType(),
            vehicle.getColor(),
            vehicle.getFuelType(),
            vehicle.getTransmission(),
            vehicle.getDrivetrain(),
            vehicle.getEngine(),
            vehicle.getMileage(),
            vehicle.getAcquisitionCost(),
            vehicle.getShowroomPrice(),
            vehicle.getImageUrl(),
            vehicle.getImageGalleryJson(),
            vehicle.getFeaturesSummary(),
            vehicle.getFeaturesDetail(),
            vehicle.getWarrantyNotes(),
            vehicle.getStatus(),
            vehicle.getPreferredGarage() == null ? null : vehicle.getPreferredGarage().getId()
        ));
        return "vehicle-edit";
    }

    @PostMapping("/vehicles/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String updateVehicle(@PathVariable Long id,
                                @Valid @ModelAttribute("vehicleForm") VehicleForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("vehicle", vehicleCatalogService.getById(id));
            model.addAttribute("garages", garagePartnerService.findAll());
            model.addAttribute("vehicleStatuses", VehicleStatus.values());
            return "vehicle-edit";
        }
        vehicleCatalogService.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Vehicle updated successfully.");
        return "redirect:/vehicles";
    }

    @GetMapping("/garage-repairs")
    public String repairs(Model model) {
        model.addAttribute("repairOrders", repairOrderService.findAll());
        model.addAttribute("vehicles", vehicleCatalogService.findAll(null));
        model.addAttribute("garages", garagePartnerService.findAll());
        model.addAttribute("repairStatuses", RepairStatus.values());
        model.addAttribute("repairForm", defaultRepairForm());
        return "garage-repairs";
    }

    @PostMapping("/garage-repairs")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String createRepair(@Valid @ModelAttribute("repairForm") RepairOrderForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("repairOrders", repairOrderService.findAll());
            model.addAttribute("vehicles", vehicleCatalogService.findAll(null));
            model.addAttribute("garages", garagePartnerService.findAll());
            model.addAttribute("repairStatuses", RepairStatus.values());
            return "garage-repairs";
        }
        repairOrderService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Garage job recorded.");
        return "redirect:/garage-repairs";
    }

    @GetMapping("/garage-repairs/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String editRepair(@PathVariable Long id, Model model) {
        var order = repairOrderService.getById(id);
        model.addAttribute("repairOrder", order);
        model.addAttribute("vehicles", vehicleCatalogService.findAll(null));
        model.addAttribute("garages", garagePartnerService.findAll());
        model.addAttribute("repairStatuses", RepairStatus.values());
        model.addAttribute("repairForm", new RepairOrderForm(
            order.getVehicle().getId(),
            order.getGaragePartner().getId(),
            order.getIssueReported(),
            order.getInspectionResults(),
            order.getSentToGarageAt(),
            order.getExpectedReturnAt(),
            order.getReturnedToShowroomAt(),
            order.getCpMaintenanceCost(),
            order.getSpMaintenanceCost(),
            order.getTotalRepairCost(),
            order.getStatus()
        ));
        return "repair-edit";
    }

    @PostMapping("/garage-repairs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String updateRepair(@PathVariable Long id,
                               @Valid @ModelAttribute("repairForm") RepairOrderForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("repairOrder", repairOrderService.getById(id));
            model.addAttribute("vehicles", vehicleCatalogService.findAll(null));
            model.addAttribute("garages", garagePartnerService.findAll());
            model.addAttribute("repairStatuses", RepairStatus.values());
            return "repair-edit";
        }
        repairOrderService.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Repair order updated.");
        return "redirect:/garage-repairs";
    }

    @GetMapping("/vehicle-sales")
    public String vehicleSales(@RequestParam(required = false) Long selectedCustomerId, Model model) {
        model.addAttribute("sales", vehicleSalesService.findAll());
        model.addAttribute("vehicles", vehicleCatalogService.findByStatus(VehicleStatus.AVAILABLE));
        model.addAttribute("dispatchReadyVehicles", vehicleCatalogService.findByStatus(VehicleStatus.READY_FOR_DISPATCH));
        model.addAttribute("customers", dealershipCustomerService.findAll());
        model.addAttribute("paymentModes", SalePaymentMode.values());
        model.addAttribute("saleForm", defaultSaleForm());
        model.addAttribute("customerForm", new CustomerForm("", "", "", "", "", "", "", ""));
        model.addAttribute("selectedCustomerId", selectedCustomerId);
        return "vehicle-sales";
    }

    @PostMapping("/vehicle-sales")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String createVehicleSale(@Valid @ModelAttribute("saleForm") VehicleSaleForm form,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("sales", vehicleSalesService.findAll());
            model.addAttribute("vehicles", vehicleCatalogService.findByStatus(VehicleStatus.AVAILABLE));
            model.addAttribute("dispatchReadyVehicles", vehicleCatalogService.findByStatus(VehicleStatus.READY_FOR_DISPATCH));
            model.addAttribute("customers", dealershipCustomerService.findAll());
            model.addAttribute("paymentModes", SalePaymentMode.values());
            model.addAttribute("customerForm", new CustomerForm("", "", "", "", "", "", "", ""));
            model.addAttribute("selectedCustomerId", form.customerId());
            return "vehicle-sales";
        }
        var sale = vehicleSalesService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Vehicle sale recorded. Dispatch slip ready.");
        return "redirect:/vehicle-sales/" + sale.getId() + "/dispatch-slip";
    }

    @PostMapping("/vehicle-sales/customers")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','STAFF')")
    public String createCustomerFromSales(@Valid @ModelAttribute("customerForm") CustomerForm form,
                                          BindingResult bindingResult,
                                          Model model,
                                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("sales", vehicleSalesService.findAll());
            model.addAttribute("vehicles", vehicleCatalogService.findByStatus(VehicleStatus.AVAILABLE));
            model.addAttribute("dispatchReadyVehicles", vehicleCatalogService.findByStatus(VehicleStatus.READY_FOR_DISPATCH));
            model.addAttribute("customers", dealershipCustomerService.findAll());
            model.addAttribute("paymentModes", SalePaymentMode.values());
            model.addAttribute("saleForm", defaultSaleForm());
            model.addAttribute("selectedCustomerId", null);
            return "vehicle-sales";
        }
        var customer = dealershipCustomerService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Customer created and ready to use in sales.");
        return "redirect:/vehicle-sales?selectedCustomerId=" + customer.getId();
    }

    @GetMapping("/vehicle-sales/{id}/dispatch-slip")
    public String dispatchSlip(@PathVariable Long id,
                               @RequestParam(defaultValue = "false") boolean print,
                               Model model) {
        model.addAttribute("sale", vehicleSalesService.getById(id));
        model.addAttribute("printMode", print);
        return "dispatch-slip";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        populateReportModel(model);
        return "dealership-reports";
    }

    @GetMapping("/reports/print")
    public String printableReports(@RequestParam(defaultValue = "false") boolean print, Model model) {
        populateReportModel(model);
        model.addAttribute("printMode", print);
        return "dealership-reports-print";
    }

    @GetMapping("/showroom-display")
    public String showroomDisplay(Model model) {
        model.addAttribute("displayVehicles", dealershipReportService.getDisplayVehicles());
        model.addAttribute("topModels", dealershipReportService.getReportSummary().topModels());
        return "showroom-display";
    }

    private void populateReportModel(Model model) {
        var reportSummary = dealershipReportService.getReportSummary();
        var vehicles = vehicleCatalogService.findAll(null);
        var sales = vehicleSalesService.findAll();
        var repairs = repairOrderService.findAll();

        model.addAttribute("reportSummary", reportSummary);
        model.addAttribute("inventoryByStatus", countByLabel(vehicles.stream()
            .collect(Collectors.groupingBy(vehicle -> vehicle.getStatus().name().replace('_', ' '), Collectors.counting()))));
        model.addAttribute("salesByMake", countByLabel(sales.stream()
            .collect(Collectors.groupingBy(sale -> sale.getVehicle().getMake(), Collectors.counting()))));
        model.addAttribute("repairsByGarage", countByLabel(repairs.stream()
            .collect(Collectors.groupingBy(order -> order.getGaragePartner().getName(), Collectors.counting()))));
        model.addAttribute("marginLeaders", sales.stream()
            .sorted((left, right) -> right.getProfitAmount().compareTo(left.getProfitAmount()))
            .limit(5)
            .toList());
        model.addAttribute("recentSales", sales.stream()
            .sorted((left, right) -> right.getSoldAt().compareTo(left.getSoldAt()))
            .limit(8)
            .toList());
        model.addAttribute("recentRepairs", repairs.stream()
            .sorted((left, right) -> right.getSentToGarageAt().compareTo(left.getSentToGarageAt()))
            .limit(8)
            .toList());
    }

    private VehicleForm defaultVehicleForm() {
        return new VehicleForm(
            "",
            "",
            2023,
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            0,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            "/images/showroom/sedan.svg",
            "",
            "",
            "",
            "",
            VehicleStatus.AVAILABLE,
            defaultGarageId()
        );
    }

    private RepairOrderForm defaultRepairForm() {
        return new RepairOrderForm(
            defaultVehicleId(),
            defaultGarageId(),
            "",
            "",
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(5),
            null,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            RepairStatus.PENDING_INSPECTION
        );
    }

    private VehicleSaleForm defaultSaleForm() {
        return new VehicleSaleForm(
            defaultVehicleId(),
            defaultCustomerId(),
            BigDecimal.ZERO,
            SalePaymentMode.FULL_PAYMENT,
            Boolean.TRUE,
            Boolean.FALSE,
            "",
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            "Showroom Desk",
            ""
        );
    }

    private Long defaultVehicleId() {
        return vehicleCatalogService.findAll(null).stream().findFirst().map(vehicle -> vehicle.getId()).orElse(1L);
    }

    private Long defaultGarageId() {
        return garagePartnerService.findAll().stream().findFirst().map(garage -> garage.getId()).orElse(1L);
    }

    private Long defaultCustomerId() {
        return dealershipCustomerService.findAll().stream().findFirst().map(customer -> customer.getId()).orElse(1L);
    }

    private List<Map<String, Object>> countByLabel(Map<String, Long> counts) {
        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        return counts.entrySet().stream()
            .sorted((left, right) -> Long.compare(right.getValue(), left.getValue()))
            .map(entry -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("label", entry.getKey());
                row.put("value", entry.getValue());
                row.put("width", Math.max(8L, Math.round((entry.getValue() * 100.0) / max)));
                return row;
            })
            .toList();
    }
}
