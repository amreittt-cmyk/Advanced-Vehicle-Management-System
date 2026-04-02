package com.superstore.inventory.service;

import com.superstore.inventory.dto.ImageUploadSession;
import com.superstore.inventory.dto.UploadCategoryStatus;
import com.superstore.inventory.dto.UploadedVehicleImage;
import org.springframework.stereotype.Service;

import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImageUploadSessionService {

    private static final List<CategoryDefinition> CATEGORY_DEFINITIONS = List.of(
        new CategoryDefinition("DASHBOARD", "Dashboard", 1),
        new CategoryDefinition("INTERIOR", "Interior", 2),
        new CategoryDefinition("FRONT", "Front", 1),
        new CategoryDefinition("FRONT_LEFT", "Front Left", 1),
        new CategoryDefinition("FRONT_RIGHT", "Front Right", 1),
        new CategoryDefinition("LEFT", "Left", 1),
        new CategoryDefinition("RIGHT", "Right", 1),
        new CategoryDefinition("REAR", "Rear", 1),
        new CategoryDefinition("REAR_LEFT", "Rear Left", 1),
        new CategoryDefinition("REAR_RIGHT", "Rear Right", 1)
    );

    private final Map<String, UploadSessionState> sessions = new ConcurrentHashMap<>();

    public ImageUploadSession createSession(String scheme, String serverName, int serverPort) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String baseUrl = buildBaseUrl(scheme, serverName, serverPort);
        String mobileUrl = baseUrl + "/mobile/vehicle-image-upload?token=" + token;
        sessions.put(token, new UploadSessionState(token, new LinkedHashMap<>(), LocalDateTime.now()));
        return buildSession(token, mobileUrl, "/mobile/vehicle-image-upload/qr?token=" + token, sessions.get(token));
    }

    public ImageUploadSession getSession(String token, String scheme, String serverName, int serverPort) {
        UploadSessionState state = sessions.get(token);
        if (state == null) {
            return null;
        }
        String baseUrl = buildBaseUrl(scheme, serverName, serverPort);
        return buildSession(token, baseUrl + "/mobile/vehicle-image-upload?token=" + token, "/mobile/vehicle-image-upload/qr?token=" + token, state);
    }

    public void attachUploadedImages(String token, String categoryCode, List<String> imageUrls) {
        UploadSessionState current = sessions.get(token);
        if (current == null || imageUrls == null || imageUrls.isEmpty()) {
            return;
        }
        Map<String, List<String>> merged = new LinkedHashMap<>(current.categorizedImageUrls());
        List<String> existing = new ArrayList<>(merged.getOrDefault(categoryCode, List.of()));
        existing.addAll(imageUrls);
        merged.put(categoryCode, existing);
        sessions.put(token, new UploadSessionState(token, merged, current.createdAt()));
    }

    public String buildBaseUrl(String scheme, String serverName, int serverPort) {
        String host = serverName;
        if ("localhost".equalsIgnoreCase(serverName) || "127.0.0.1".equals(serverName)) {
            host = resolveLocalIpv4().orElse(serverName);
        }
        boolean defaultPort = ("http".equalsIgnoreCase(scheme) && serverPort == 80)
            || ("https".equalsIgnoreCase(scheme) && serverPort == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + serverPort);
    }

    private java.util.Optional<String> resolveLocalIpv4() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                if (!networkInterface.isUp() || networkInterface.isLoopback()) {
                    continue;
                }
                Enumeration<java.net.InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    var address = addresses.nextElement();
                    if (address instanceof Inet4Address inet4Address && address.isSiteLocalAddress()) {
                        return java.util.Optional.of(inet4Address.getHostAddress());
                    }
                }
            }
        } catch (SocketException ignored) {
        }
        return java.util.Optional.empty();
    }

    private ImageUploadSession buildSession(String token, String mobileUrl, String qrUrl, UploadSessionState state) {
        List<UploadedVehicleImage> uploadedImages = state.categorizedImageUrls().entrySet().stream()
            .flatMap(entry -> entry.getValue().stream().map(url -> new UploadedVehicleImage(entry.getKey(), resolveLabel(entry.getKey()), url)))
            .toList();
        List<UploadCategoryStatus> categoryStatuses = CATEGORY_DEFINITIONS.stream()
            .map(definition -> new UploadCategoryStatus(
                definition.code(),
                definition.label(),
                definition.minimumRequired(),
                state.categorizedImageUrls().getOrDefault(definition.code(), List.of()).size(),
                state.categorizedImageUrls().getOrDefault(definition.code(), List.of()).size() >= definition.minimumRequired()
            ))
            .toList();
        boolean complete = categoryStatuses.stream().allMatch(UploadCategoryStatus::mandatorySatisfied);
        String primaryImage = state.categorizedImageUrls().getOrDefault("DASHBOARD", List.of()).stream().findFirst()
            .or(() -> uploadedImages.stream().map(UploadedVehicleImage::imageUrl).findFirst())
            .orElse(null);
        return new ImageUploadSession(token, mobileUrl, qrUrl, primaryImage, uploadedImages, categoryStatuses, complete, state.createdAt());
    }

    private String resolveLabel(String categoryCode) {
        return CATEGORY_DEFINITIONS.stream()
            .filter(definition -> definition.code().equals(categoryCode))
            .map(CategoryDefinition::label)
            .findFirst()
            .orElse(categoryCode);
    }

    private record UploadSessionState(String token, Map<String, List<String>> categorizedImageUrls, LocalDateTime createdAt) {
    }

    private record CategoryDefinition(String code, String label, int minimumRequired) {
    }
}
