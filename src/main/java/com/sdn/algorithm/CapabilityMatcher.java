package com.sdn.algorithm;

import com.sdn.entity.Capability;
import org.springframework.stereotype.Component;

@Component
public class CapabilityMatcher {

    public double match(Capability source, Capability target) {
        if (source == null || target == null) {
            return 0.0;
        }

        double protocolScore = calculateProtocolMatch(source.getProtocol(), target.getProtocol());
        double typeScore = calculateTypeMatch(source.getType(), target.getType());
        double formatScore = calculateFormatMatch(source.getDataFormat(), target.getDataFormat());

        // Weighted average: protocol (40%), type (30%), format (30%)
        return (protocolScore * 40.0) + (typeScore * 30.0) + (formatScore * 30.0);
    }

    private double calculateProtocolMatch(String p1, String p2) {
        if (p1 == null || p2 == null) return 0.0;
        p1 = p1.trim().toUpperCase();
        p2 = p2.trim().toUpperCase();

        if (p1.equals(p2)) return 1.0;

        // Secure to non-secure variations
        if ((p1.equals("HTTPS") && p2.equals("HTTP")) || (p1.equals("HTTP") && p2.equals("HTTPS"))) {
            return 0.8;
        }
        if ((p1.equals("WSS") && p2.equals("WS")) || (p1.equals("WS") && p2.equals("WSS"))) {
            return 0.8;
        }

        // Web socket vs HTTP
        if ((p1.startsWith("WS") && p2.startsWith("HTTP")) || (p1.startsWith("HTTP") && p2.startsWith("WS"))) {
            return 0.3; // low compatibility but bridging is possible
        }

        return 0.0;
    }

    private double calculateTypeMatch(String t1, String t2) {
        if (t1 == null || t2 == null) return 0.0;
        t1 = t1.trim().toUpperCase();
        t2 = t2.trim().toUpperCase();

        if (t1.equals(t2)) return 1.0;

        // REST to SOAP bridging is common but requires translation
        if ((t1.equals("REST") && t2.equals("SOAP")) || (t1.equals("SOAP") && t2.equals("REST"))) {
            return 0.5;
        }

        // GRPC vs others is highly incompatible
        return 0.1;
    }

    private double calculateFormatMatch(String f1, String f2) {
        if (f1 == null || f2 == null) return 0.0;
        f1 = f1.trim().toUpperCase();
        f2 = f2.trim().toUpperCase();

        if (f1.equals(f2)) return 1.0;

        // JSON to XML conversion is trivial
        if ((f1.equals("JSON") && f2.equals("XML")) || (f1.equals("XML") && f2.equals("JSON"))) {
            return 0.6;
        }

        // Binary protocols (protobuf) to text
        return 0.2;
    }
}
