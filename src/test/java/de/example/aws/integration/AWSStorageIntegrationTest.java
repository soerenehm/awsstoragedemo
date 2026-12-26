package de.example.aws.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class AWSStorageIntegrationTest {

    @Value("${aws.s3.bucket}")
    String bucketName;
    @Value("${aws.s3.endpointUrl}")
    String endpointUrl;

    @Autowired
    private RestTestClient restTestClient;

    @Test
    public void shouldUploadFile() {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ClassPathResource("/projects.json"));

        restTestClient.post().uri("/s3/uploadFile")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    public void shouldDeleteFile() {
        restTestClient.delete().uri("/s3/deleteFile")
                .header("url", fileUrl())
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Successfully deleted");
    }

    @Test
    public void shouldGetFile() {
        byte[] bytes = restTestClient.get().uri("/s3/getFile")
                .header("url", fileUrl())
                .exchange()
                .expectStatus().isOk()
                .expectBody(byte[].class)
                .returnResult()
                .getResponseBody();

        assertThat(new String(bytes, StandardCharsets.UTF_8), containsString("Online-Versandhandel"));
    }

    private String fileUrl() {
        return endpointUrl + "/" + bucketName + "/" + "projects.json";
    }
}
