package com.vidu3.baitap3;

import com.vidu3.baitap3.dto.RegisterDTO;
import com.vidu3.baitap3.dto.ProductDTO;
import com.vidu3.baitap3.entity.User;
import com.vidu3.baitap3.repository.UserRepository;
import com.vidu3.baitap3.service.AuthService;
import com.vidu3.baitap3.service.ProductService;
import java.math.BigDecimal;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(Baitap3ApplicationTests.MailConfig.class)
class Baitap3ApplicationTests {
 @TestConfiguration static class MailConfig {
  @Bean @Primary JavaMailSender testMailSender() { return mock(JavaMailSender.class); }
 }
 @Autowired AuthService auth;
 @Autowired UserRepository users;
 @Autowired com.vidu3.baitap3.repository.RoleRepository roles;
 @Autowired com.vidu3.baitap3.service.UserService userService;
 @Autowired ProductService products;
 @Autowired JavaMailSender mail;
 @Autowired PasswordEncoder encoder;
 @org.springframework.boot.test.web.server.LocalServerPort int port;

 private String latestOtp() {
  var captor=org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
  verify(mail, atLeastOnce()).send(captor.capture());
  String text=captor.getValue().getText();
  var match=Pattern.compile("\\b[0-9]{6}\\b").matcher(text);
  assertThat(match.find()).isTrue();
  return match.group();
 }
 @Test void registrationResetAndProductOwnership() {
  reset(mail);
  RegisterDTO dto=new RegisterDTO(); dto.setUsername("alice"); dto.setEmail("alice@example.com"); dto.setFullName("Alice"); dto.setPassword("password1"); dto.setConfirmPassword("password1");
  auth.register(dto);
  assertThat(users.findByUsername("alice").orElseThrow().isEnabled()).isFalse();
  String registerOtp=latestOtp();
  assertThat(auth.activate(dto.getEmail(),"999999".equals(registerOtp)?"000000":"999999")).isFalse();
  assertThat(auth.activate(dto.getEmail(),registerOtp)).isTrue();
  assertThat(auth.activate(dto.getEmail(),registerOtp)).isFalse();
  assertThat(users.findByUsername("alice").orElseThrow().isEnabled()).isTrue();
  reset(mail); auth.forgot(dto.getEmail()); String resetOtp=latestOtp();
  assertThat(auth.reset(dto.getEmail(),resetOtp,"newpassword")).isTrue();
  assertThat(auth.reset(dto.getEmail(),resetOtp,"anotherpassword")).isFalse();
  User updated=users.findByUsername("alice").orElseThrow(); assertThat(encoder.matches("newpassword",updated.getPassword())).isTrue();
  ProductDTO product=new ProductDTO(); product.setName("Laptop"); product.setPrice(new BigDecimal("12.50")); products.save(null,product,null,"alice",false);
  var result=products.search("laptop",0,10); assertThat(result.getTotalElements()).isEqualTo(1);
  Long id=result.getContent().getFirst().getId();
  assertThatThrownBy(() -> products.get(id,"someone-else",false)).isInstanceOf(AccessDeniedException.class);
  assertThat(products.get(id,"admin",true).getUsername()).isEqualTo("alice");
 }
 @Test void pagesRenderAndSecurityUsesSession() throws Exception {
  reset(mail);
  RegisterDTO dto=new RegisterDTO(); dto.setUsername("webuser"); dto.setEmail("web@example.com"); dto.setFullName("Web User"); dto.setPassword("password1"); dto.setConfirmPassword("password1");
  auth.register(dto); assertThat(auth.activate(dto.getEmail(),latestOtp())).isTrue();
  var client=java.net.http.HttpClient.newBuilder().cookieHandler(new java.net.CookieManager(null,java.net.CookiePolicy.ACCEPT_ALL)).followRedirects(java.net.http.HttpClient.Redirect.NEVER).build();
  var base="http://localhost:"+port;
  java.util.function.Function<String,java.net.http.HttpRequest> get=path -> java.net.http.HttpRequest.newBuilder(java.net.URI.create(base+path)).GET().build();
  for(String path: java.util.List.of("/login","/register","/verify-otp","/forgot-password","/reset-password")) {
   var response=client.send(get.apply(path),java.net.http.HttpResponse.BodyHandlers.ofString());
   assertThat(response.statusCode()).as(path).isEqualTo(200);
  }
  var loginPage=client.send(get.apply("/login"),java.net.http.HttpResponse.BodyHandlers.ofString());
  var csrf=Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(loginPage.body()); assertThat(csrf.find()).isTrue();
  String body="username=webuser&password=password1&_csrf="+java.net.URLEncoder.encode(csrf.group(1),java.nio.charset.StandardCharsets.UTF_8);
  var request=java.net.http.HttpRequest.newBuilder(java.net.URI.create(base+"/login")).header("Content-Type","application/x-www-form-urlencoded").POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
  assertThat(client.send(request,java.net.http.HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(302);
  for(String path: java.util.List.of("/","/products","/products/create")) {
   var response=client.send(get.apply(path),java.net.http.HttpResponse.BodyHandlers.ofString()); assertThat(response.statusCode()).as(path+" "+response.body()).isEqualTo(200);
  }
  assertThat(client.send(get.apply("/users"),java.net.http.HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(403);
  User adminUser=users.findByUsername("webuser").orElseThrow(); adminUser.setRole(roles.findByName("ROLE_ADMIN").orElseThrow()); users.save(adminUser);
  assertThat(userService.get(adminUser.getId()).getPassword()).isNull();
  client=java.net.http.HttpClient.newBuilder().cookieHandler(new java.net.CookieManager(null,java.net.CookiePolicy.ACCEPT_ALL)).followRedirects(java.net.http.HttpClient.Redirect.NEVER).build();
  loginPage=client.send(get.apply("/login"),java.net.http.HttpResponse.BodyHandlers.ofString()); csrf=Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(loginPage.body()); assertThat(csrf.find()).isTrue();
  body="username=webuser&password=password1&_csrf="+java.net.URLEncoder.encode(csrf.group(1),java.nio.charset.StandardCharsets.UTF_8);
  request=java.net.http.HttpRequest.newBuilder(java.net.URI.create(base+"/login")).header("Content-Type","application/x-www-form-urlencoded").POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
  assertThat(client.send(request,java.net.http.HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(302);
  for(String path: java.util.List.of("/users","/users/create","/users/edit/"+adminUser.getId())) {
   var response=client.send(get.apply(path),java.net.http.HttpResponse.BodyHandlers.ofString()); assertThat(response.statusCode()).as(path+" "+response.body()).isEqualTo(200);
  }

 }

}
