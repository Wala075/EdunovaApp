package Edunova.Config;

import java.io.InputStream;
import java.net.InetAddress;
import java.util.Properties;

public class AppConfig {
    private static final Properties props = new Properties();

    static {
        try (InputStream in = AppConfig.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                props.load(in);
                System.out.println("[AppConfig] config.properties chargé");
            } else {
                System.err.println("[AppConfig] /config.properties INTROUVABLE");
            }
        } catch (Exception e) {
            System.err.println("[AppConfig] Erreur chargement config : " + e.getMessage());
        }
    }

    private AppConfig() {}

    public static String get(String key) {
        return props.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try { return Integer.parseInt(props.getProperty(key)); }
        catch (Exception e) { return defaultValue; }
    }

    /** Permet d'injecter dynamiquement l'URL publique ngrok au démarrage. */
    public static void setPublicUrl(String url) {
        if (url != null && !url.isBlank()) {
            props.setProperty("attendance.public.url", url);
            System.out.println("[AppConfig] URL publique définie : " + url);
        }
    }

    /**
     * Retourne l'IP LAN réelle de la machine (WiFi ou Ethernet).
     * Parcourt toutes les interfaces réseau et retourne la première
     * adresse IPv4 non-loopback, non-virtuelle, qui commence par
     * 192.168, 10., ou 172. — c'est-à-dire une vraie IP locale.
     */
    public static String getLocalIp() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> interfaces =
                    java.net.NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                java.net.NetworkInterface ni = interfaces.nextElement();
                // Ignorer les interfaces désactivées, loopback et virtuelles
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;

                java.util.Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    // On veut uniquement IPv4, non-loopback
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        // Priorité aux plages LAN classiques
                        if (ip.startsWith("192.168.") || ip.startsWith("10.")
                                || ip.startsWith("172.")) {
                            return ip;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[AppConfig] Erreur détection IP : " + e.getMessage());
        }
        // Fallback
        try { return InetAddress.getLocalHost().getHostAddress(); }
        catch (Exception e) { return "127.0.0.1"; }
    }
}
