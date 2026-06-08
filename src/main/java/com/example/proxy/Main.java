package com.example.proxy;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

public class Main {

    public static void main(String[] args) {
        RealImage.resetCounter();

        System.out.println("=== Virtual Proxy (lazy loading) ===");
        Image[] gallery = {
                new VirtualImageProxy("foto1.jpg", 5_000_000),
                new VirtualImageProxy("foto2.jpg", 6_000_000),
                new VirtualImageProxy("foto3.jpg", 4_000_000),
        };
        for (Image img : gallery) {
            System.out.println("  metadata: " + img.getPath() + " - " + img.getSizeBytes() + " bytes");
        }
        System.out.println("  Imagens reais criadas até aqui: " + RealImage.instancesCreated() + " (esperado: 0)");

        System.out.println("  render foto2 -> " + gallery[1].render());
        System.out.println("  Imagens reais criadas: " + RealImage.instancesCreated() + " (esperado: 1)");

        gallery[1].render();
        System.out.println("  Imagens reais após 2º render da mesma: " + RealImage.instancesCreated() + " (esperado: 1)");

        System.out.println();
        System.out.println("=== Protection Proxy ===");
        Image restricted = new ProtectionImageProxy(
                new VirtualImageProxy("salarios.png", 200_000),
                new HashSet<>(Arrays.asList("admin")),
                "guest");

        System.out.println("  path = " + restricted.getPath());
        try {
            restricted.render();
        } catch (SecurityException ex) {
            System.out.println("  render bloqueado: " + ex.getMessage());
        }

        Image asAdmin = new ProtectionImageProxy(
                new VirtualImageProxy("salarios.png", 200_000),
                new HashSet<>(Arrays.asList("admin")),
                "admin");
        System.out.println("  render como admin -> " + asAdmin.render());

        System.out.println();
        System.out.println("=== Composição: Protection( Logging( Virtual ) ) ===");
        LoggingImageProxy logging = new LoggingImageProxy(new VirtualImageProxy("relatorio.pdf", 1_000_000));
        Image stacked = new ProtectionImageProxy(
                logging,
                new HashSet<>(Collections.singletonList("admin")),
                "admin");
        stacked.getPath();
        stacked.getSizeBytes();
        stacked.render();
        System.out.println("  log capturado: " + logging.getLog());
    }
}
