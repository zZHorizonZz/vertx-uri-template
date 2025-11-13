/*
 * Copyright (c) 2011-2022 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0, or the Apache License, Version 2.0
 * which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 */
package io.vertx.tests.uritemplate;

import io.vertx.uritemplate.UriTemplate;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class MatchTest {

  @Test
  public void testSimpleStringExpansion() {
    UriTemplate template = UriTemplate.of("https://example.com/hotels/{hotel}/bookings/{booking}");
    Map<String, String> result = template.match("https://example.com/hotels/1/bookings/42");

    assertNotNull(result);
    assertEquals("1", result.get("hotel"));
    assertEquals("42", result.get("booking"));
  }

  @Test
  public void testSimpleStringExpansionWithMultipleVariables() {
    UriTemplate template = UriTemplate.of("/users/{user}/repos/{repo}");
    Map<String, String> result = template.match("/users/octocat/repos/Hello-World");

    assertNotNull(result);
    assertEquals("octocat", result.get("user"));
    assertEquals("Hello-World", result.get("repo"));
  }

  @Test
  public void testSimpleStringExpansionWithPercentEncoding() {
    UriTemplate template = UriTemplate.of("/path/{value}");
    Map<String, String> result = template.match("/path/hello%20world");

    assertNotNull(result);
    assertEquals("hello world", result.get("value"));
  }

  @Test
  public void testSimpleStringExpansionWithSpecialCharacters() {
    UriTemplate template = UriTemplate.of("/path/{value}");
    Map<String, String> result = template.match("/path/%E2%82%AC");

    assertNotNull(result);
    assertEquals("\u20AC", result.get("value"));
  }

  @Test
  public void testPathSegmentExpansion() {
    UriTemplate template = UriTemplate.of("/path{/segments}/file");
    Map<String, String> result = template.match("/path/a/file");

    assertNotNull(result);
    assertEquals("a", result.get("segments"));
  }

  @Test
  public void testFormStyleQueryExpansion() {
    UriTemplate template = UriTemplate.of("/search{?q}");
    Map<String, String> result = template.match("/search?q=URI%20Templates");

    assertNotNull(result);
    assertEquals("URI Templates", result.get("q"));
  }

  @Test
  public void testFormStyleQueryExpansionWithMultipleParams() {
    UriTemplate template = UriTemplate.of("/search{?q,page}");
    Map<String, String> result = template.match("/search?q=test&page=2");

    assertNotNull(result);
    assertEquals("test", result.get("q"));
    assertEquals("2", result.get("page"));
  }

  @Test
  public void testFormStyleQueryContinuation() {
    UriTemplate template = UriTemplate.of("/search?sort=asc{&q,page}");
    Map<String, String> result = template.match("/search?sort=asc&q=test&page=2");

    assertNotNull(result);
    assertEquals("test", result.get("q"));
    assertEquals("2", result.get("page"));
  }

  @Test
  public void testReservedExpansion() {
    UriTemplate template = UriTemplate.of("/path/{+value}");
    Map<String, String> result = template.match("/path/hello/world");

    assertNotNull(result);
    assertEquals("hello/world", result.get("value"));
  }

  @Test
  public void testFragmentExpansion() {
    UriTemplate template = UriTemplate.of("/page{#section}");
    Map<String, String> result = template.match("/page#introduction");

    assertNotNull(result);
    assertEquals("introduction", result.get("section"));
  }

  @Test
  public void testLabelExpansion() {
    UriTemplate template = UriTemplate.of("/path{.format}");
    Map<String, String> result = template.match("/path.json");

    assertNotNull(result);
    assertEquals("json", result.get("format"));
  }

  @Test
  public void testPathStyleParameterExpansion() {
    UriTemplate template = UriTemplate.of("/path{;param}");
    Map<String, String> result = template.match("/path;param=value");

    assertNotNull(result);
    assertEquals("value", result.get("param"));
  }

  @Test
  public void testNoMatch() {
    UriTemplate template = UriTemplate.of("/users/{user}/repos/{repo}");
    Map<String, String> result = template.match("/projects/foo/bar");

    assertNull(result);
  }

  @Test
  public void testNoMatchIncompletePath() {
    UriTemplate template = UriTemplate.of("/users/{user}/repos/{repo}");
    Map<String, String> result = template.match("/users/octocat");

    assertNull(result);
  }

  @Test
  public void testNoMatchExtraPath() {
    UriTemplate template = UriTemplate.of("/users/{user}");
    Map<String, String> result = template.match("/users/octocat/extra");

    assertNull(result);
  }

  @Test
  public void testMatchWithEmptyValue() {
    UriTemplate template = UriTemplate.of("/path/{value}/end");
    Map<String, String> result = template.match("/path//end");

    // Empty values between slashes can match, yielding an empty map
    assertNotNull(result);
    // The value would be empty, so it's not added to the result
    assertEquals(0, result.size());
  }

  @Test
  public void testMatchNull() {
    UriTemplate template = UriTemplate.of("/path/{value}");
    Map<String, String> result = template.match(null);

    assertNull(result);
  }

  @Test
  public void testMatchWithCommaDelimiter() {
    UriTemplate template = UriTemplate.of("/path/{var1,var2}");
    Map<String, String> result = template.match("/path/val1,val2");

    assertNotNull(result);
    assertEquals("val1", result.get("var1"));
    assertEquals("val2", result.get("var2"));
  }

  @Test
  public void testMatchWithLiteralsOnly() {
    UriTemplate template = UriTemplate.of("/path/to/resource");
    Map<String, String> result = template.match("/path/to/resource");

    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  public void testMatchWithLiteralsOnlyNoMatch() {
    UriTemplate template = UriTemplate.of("/path/to/resource");
    Map<String, String> result = template.match("/path/to/other");

    assertNull(result);
  }

  @Test
  public void testMatchWithSurrogatePair() {
    UriTemplate template = UriTemplate.of("/emoji/{value}");
    Map<String, String> result = template.match("/emoji/%F0%9F%8C%89");

    assertNotNull(result);
    assertEquals("\ud83c\udf09", result.get("value"));
  }

  @Test
  public void testMatchDotNotation() {
    UriTemplate template = UriTemplate.of("/path/{foo.bar}");
    Map<String, String> result = template.match("/path/value");

    assertNotNull(result);
    assertEquals("value", result.get("foo.bar"));
  }

  @Test
  public void testMatchWithUnderscore() {
    UriTemplate template = UriTemplate.of("/api/{api_version}/{resource_type}");
    Map<String, String> result = template.match("/api/v1/user-profile");

    assertNotNull(result);
    assertEquals("v1", result.get("api_version"));
    assertEquals("user-profile", result.get("resource_type"));
  }

  @Test
  public void testMatchComplexUri() {
    UriTemplate template = UriTemplate.of("https://{host}/api/{version}/users/{id}{?fields,limit}");
    Map<String, String> result = template.match("https://api.example.com/api/v2/users/12345?fields=name%2Cemail&limit=10");

    assertNotNull(result);
    assertEquals("api.example.com", result.get("host"));
    assertEquals("v2", result.get("version"));
    assertEquals("12345", result.get("id"));
    assertEquals("name,email", result.get("fields"));
    assertEquals("10", result.get("limit"));
  }
}
