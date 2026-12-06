package lt.vgtu.konspektai.e2e;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Tik e2e testams: serverinė dalis gamyboje sąsajos nepateikia, todėl testuose surinktas React klientas
 * ({@code conspect-sharing-ui/dist}, {@code npm run build}) pateikiamas tame pačiame prievade kaip API.
 * Kliento maršrutams (pvz., {@code /materials/123}) grąžinamas {@code index.html}.
 */
@TestConfiguration(proxyBeanMethods = false)
public class UiTestConfig implements WebMvcConfigurer {

    static final Path DIST = Path.of(System.getProperty("e2e.ui.dist", "../conspect-sharing-ui/dist"))
            .toAbsolutePath().normalize();

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path index = DIST.resolve("index.html");
        if (!Files.isRegularFile(index)) {
            throw new IllegalStateException("Nerasta surinkta sąsaja " + index
                    + " – paleiskite `npm run build` kataloge conspect-sharing-ui.");
        }
        registry.addResourceHandler("/**")
                .addResourceLocations(DIST.toUri().toString())
                .resourceChain(false)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String path, Resource location) throws IOException {
                        Resource requested = location.createRelative(path);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (path.startsWith("api/") || path.startsWith("ws/") || path.contains(".")) {
                            return null;
                        }
                        return new FileSystemResource(index);
                    }
                });
    }
}
