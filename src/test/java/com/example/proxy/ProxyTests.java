package com.example.proxy;

import static com.example.proxy.TestRunner.assertEquals;
import static com.example.proxy.TestRunner.assertFalse;
import static com.example.proxy.TestRunner.assertThrows;
import static com.example.proxy.TestRunner.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class ProxyTests {

    public void testVirtualDoesNotLoadOnConstruction() {
        RealImage.resetCounter();
        VirtualImageProxy proxy = new VirtualImageProxy("a.jpg", 1000);
        assertFalse(proxy.isLoaded(), "Não está carregada ao criar");
        assertEquals(0, RealImage.instancesCreated(), "Nenhuma RealImage criada");
    }

    public void testVirtualMetadataDoesNotLoad() {
        RealImage.resetCounter();
        VirtualImageProxy proxy = new VirtualImageProxy("a.jpg", 1000);
        assertEquals("a.jpg", proxy.getPath(), "path");
        assertEquals(1000, proxy.getSizeBytes(), "size");
        assertEquals(0, RealImage.instancesCreated(), "Ainda sem carregar");
        assertFalse(proxy.isLoaded(), "Ainda não carregada");
    }

    public void testVirtualLoadsOnFirstRender() {
        RealImage.resetCounter();
        VirtualImageProxy proxy = new VirtualImageProxy("a.jpg", 1000);
        proxy.render();
        assertTrue(proxy.isLoaded(), "Carregada após render");
        assertEquals(1, RealImage.instancesCreated(), "1 RealImage criada");
        assertEquals(1, proxy.loadCount(), "loadCount=1");
    }

    public void testVirtualRenderIsCached() {
        RealImage.resetCounter();
        VirtualImageProxy proxy = new VirtualImageProxy("a.jpg", 1000);
        String r1 = proxy.render();
        String r2 = proxy.render();
        String r3 = proxy.render();
        assertEquals(r1, r2, "render é determinístico");
        assertEquals(r2, r3, "render é determinístico");
        assertEquals(1, RealImage.instancesCreated(), "Ainda 1 RealImage");
        assertEquals(1, proxy.loadCount(), "loadCount continua 1");
    }

    public void testVirtualLazyAcrossManyProxies() {
        RealImage.resetCounter();
        VirtualImageProxy[] gallery = {
                new VirtualImageProxy("1.jpg", 100),
                new VirtualImageProxy("2.jpg", 200),
                new VirtualImageProxy("3.jpg", 300),
                new VirtualImageProxy("4.jpg", 400),
        };
        for (VirtualImageProxy p : gallery) p.getSizeBytes();
        assertEquals(0, RealImage.instancesCreated(), "Lista metadados não carrega");

        gallery[2].render();
        assertEquals(1, RealImage.instancesCreated(), "Só a renderizada é instanciada");
    }

    public void testProtectionDeniesUnauthorizedRender() {
        Image base = new RealImage("secret.png", 100);
        Image protectedImg = new ProtectionImageProxy(
                base, new HashSet<>(Arrays.asList("admin")), "guest");
        assertThrows(SecurityException.class, protectedImg::render,
                "guest não pode renderizar");
    }

    public void testProtectionAllowsAuthorizedRender() {
        Image base = new RealImage("secret.png", 100);
        Image protectedImg = new ProtectionImageProxy(
                base, new HashSet<>(Arrays.asList("admin", "editor")), "editor");
        String out = protectedImg.render();
        assertTrue(out.contains("secret.png"), "render funcionou");
    }

    public void testProtectionAllowsMetadataForAll() {
        Image base = new RealImage("secret.png", 9999);
        Image protectedImg = new ProtectionImageProxy(
                base, new HashSet<>(Arrays.asList("admin")), "guest");
        assertEquals("secret.png", protectedImg.getPath(), "path ok");
        assertEquals(9999, protectedImg.getSizeBytes(), "size ok");
    }

    public void testLoggingRecordsCalls() {
        LoggingImageProxy logging = new LoggingImageProxy(new RealImage("a.png", 10));
        logging.getPath();
        logging.getSizeBytes();
        logging.render();
        List<String> log = logging.getLog();
        assertEquals(3, log.size(), "3 chamadas registradas");
        assertTrue(log.get(0).contains("getPath"), "primeiro = getPath");
        assertTrue(log.get(1).contains("getSizeBytes"), "segundo = getSizeBytes");
        assertTrue(log.get(2).contains("render"), "terceiro = render");
    }

    public void testLoggingDoesNotChangeBehavior() {
        Image real = new RealImage("a.png", 10);
        Image proxied = new LoggingImageProxy(new RealImage("a.png", 10));
        assertEquals(real.getPath(), proxied.getPath(), "path igual");
        assertEquals(real.getSizeBytes(), proxied.getSizeBytes(), "size igual");
        assertEquals(real.render(), proxied.render(), "render igual");
    }

    public void testCompositionOfProxies() {
        RealImage.resetCounter();
        VirtualImageProxy v = new VirtualImageProxy("doc.pdf", 500);
        LoggingImageProxy l = new LoggingImageProxy(v);
        Image stacked = new ProtectionImageProxy(
                l, new HashSet<>(Collections.singletonList("admin")), "admin");

        stacked.getPath();
        stacked.getSizeBytes();
        assertEquals(0, RealImage.instancesCreated(), "Metadados não carregam o real");
        assertFalse(v.isLoaded(), "Virtual ainda preguiçoso");

        stacked.render();
        assertTrue(v.isLoaded(), "Virtual carregou no render");
        assertEquals(1, RealImage.instancesCreated(), "Só 1 RealImage criada");
        assertEquals(3, l.getLog().size(), "Logging registrou as 3 chamadas");
    }

    public void testProtectionShortCircuitsBeforeVirtualLoad() {
        RealImage.resetCounter();
        VirtualImageProxy v = new VirtualImageProxy("doc.pdf", 500);
        Image stacked = new ProtectionImageProxy(
                v, new HashSet<>(Collections.singletonList("admin")), "guest");

        assertThrows(SecurityException.class, stacked::render,
                "render como guest deve falhar");
        assertFalse(v.isLoaded(), "Virtual nem foi tocado");
        assertEquals(0, RealImage.instancesCreated(), "Nada carregado");
    }

    public static void main(String[] args) {
        int code = TestRunner.run(ProxyTests.class);
        System.exit(code);
    }
}
