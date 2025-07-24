package io.quarkiverse.quarkus.cloakedai.it;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import com.ironcorelabs.ironcore_alloy_java.Standalone;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class CloakedaiResourceTest {

    @Inject
    Standalone standalone;

    @Test
    public void assertStandalone() {
        System.out.println(standalone);
    }
}
