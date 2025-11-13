package examples;

import io.vertx.docgen.Source;
import io.vertx.uritemplate.UriTemplate;
import io.vertx.uritemplate.Variables;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Source
public class UriTemplateExamples {

  public void exampleCreate() {
    UriTemplate template = UriTemplate.of("http://{host}/product/{id}{?sort}");
  }

  public void exampleInvalid() {
    UriTemplate template = UriTemplate.of("{!invalid}}"); // Will throw an exception
  }

  public void exampleExpansion() {
    UriTemplate template = UriTemplate.of("http://{host}/product/{id}{?sort}");
    String uri = template.expandToString(Variables
      .variables()
      .set("host", "localhost")
      .set("id", "12345")
      .set("sort", "price")
    );
  }

  public void exampleSingleValueVariable(Variables variables) {
    variables.set("server", "localhost");
    variables.set("port", "8080");
  }

  public void exampleListVariable(Variables variables) {
    variables.set("ids", Arrays.asList("123", "456"));
  }

  public void exampleMapVariable(Variables variables) {
    Map<String, String> query = new HashMap<>();
    query.put("firstName", "Dale");
    query.put("lastName", "Cooper");
    variables.set("query", query);
  }

  public void exampleMatch() {
    UriTemplate template = UriTemplate.of("https://example.com/hotels/{hotel}/bookings/{booking}");
    Map<String, String> result = template.match("https://example.com/hotels/1/bookings/42");
    // result contains: {hotel=1, booking=42}
    String hotelId = result.get("hotel");
    String bookingId = result.get("booking");
  }

  public void exampleMatchWithQuery() {
    UriTemplate template = UriTemplate.of("/search{?q,page}");
    Map<String, String> result = template.match("/search?q=test&page=2");
    // result contains: {q=test, page=2}
    String query = result.get("q");
    String page = result.get("page");
  }

  public void exampleMatchNoMatch() {
    UriTemplate template = UriTemplate.of("/users/{user}/repos/{repo}");
    Map<String, String> result = template.match("/projects/foo/bar");
    // result is null when the URI doesn't match the template
    if (result == null) {
      System.out.println("URI does not match template");
    }
  }
}
