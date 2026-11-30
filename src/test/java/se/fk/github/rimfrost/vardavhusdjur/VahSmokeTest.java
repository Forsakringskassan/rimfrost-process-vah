package se.fk.github.rimfrost.vardavhusdjur;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import se.fk.rimfrost.HandlaggningResponseMessagePayload;
import se.fk.rimfrost.framework.regel.RegelRequestMessagePayload;
import se.fk.rimfrost.framework.regel.Utfall;
import se.fk.rimfrost.framework.regel.oul.RegelOulCancelledMessagePayload;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class VahSmokeTest extends VahTestBase
{
   private static final String processvyUrl = "/process/vah";
   private static final String handlaggningInstanceBaseUrl = "http://rimfrost-k8s-handlaggning:8080";

   @Test
   void testVahSmoke() throws Exception
   {
      var handlaggningId = UUID.randomUUID().toString();
      System.out.println("Starting testVahSmoke");

      CompletableFuture<Void> responderRtfMaskinell = startKafkaResponder(rtfMaskinellRequestTopic,
            rtfMaskinellResponseTopic, Utfall.UTREDNING, handlaggningId);
      CompletableFuture<Void> responderRtfManuellKomplettering = startKafkaResponder(rtfManuellKompletteringRequestTopic,
            rtfManuellKompletteringResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderRtfManuell = startKafkaResponder(rtfManuellRequestTopic,
            rtfManuellResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderBekraftaBeslut = startKafkaResponder(bekraftaBeslutRequestTopic,
            bekraftaBeslutResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderKommunicering = startKafkaResponder(kommuniceringRequestTopic, kommuniceringResponseTopic,
            Utfall.JA, handlaggningId);

      sendVahHandlaggningRequest(handlaggningId, "A1");

      String rtfMaskinellRequest = readKafkaRequestMessage(rtfMaskinellRequestTopic, handlaggningId);
      System.out.println("Received rtfMaskinellRequest: " + rtfMaskinellRequest);
      RegelRequestMessagePayload rtfMaskinellRequestMessagePayload = mapper.readValue(rtfMaskinellRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, rtfMaskinellRequestMessagePayload.getData().getHandlaggningId());
      assertEquals("d4ab4820-68d9-41e0-abe1-cd8f9865d275", rtfMaskinellRequestMessagePayload.getData().getAktivitetId());
      assertEquals(processvyUrl, rtfMaskinellRequestMessagePayload.getData().getProcessvyUrl());
      assertEquals(handlaggningInstanceBaseUrl, rtfMaskinellRequestMessagePayload.getData().getHandlaggningInstanceBaseUrl());

      responderRtfMaskinell.get(topicTimeout, TimeUnit.SECONDS);

      String rtfManuellKompletteringRequest = readKafkaRequestMessage(rtfManuellKompletteringRequestTopic, handlaggningId);
      System.out.println("Received rtfManuellKompletteringRequest: " + rtfManuellKompletteringRequest);
      RegelRequestMessagePayload rtfManuellKompletteringRequestMessagePayload = mapper.readValue(rtfManuellKompletteringRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, rtfManuellKompletteringRequestMessagePayload.getData().getHandlaggningId());
      assertEquals("c58dd666-b3c1-4a30-91b8-76c3495668c6",
            rtfManuellKompletteringRequestMessagePayload.getData().getAktivitetId());
      assertEquals(processvyUrl, rtfManuellKompletteringRequestMessagePayload.getData().getProcessvyUrl());
      assertEquals(handlaggningInstanceBaseUrl,
            rtfManuellKompletteringRequestMessagePayload.getData().getHandlaggningInstanceBaseUrl());

      responderRtfManuellKomplettering.get(topicTimeout, TimeUnit.SECONDS);

      String rtfManuellRequest = readKafkaRequestMessage(rtfManuellRequestTopic, handlaggningId);
      System.out.println("Received rtfManuellRequest: " + rtfManuellRequest);
      RegelRequestMessagePayload rtfManuellRequestMessagePayload = mapper.readValue(rtfManuellRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, rtfManuellRequestMessagePayload.getData().getHandlaggningId());
      assertEquals("c58dd666-b3c1-4a30-91b8-76c3495668c6", rtfManuellRequestMessagePayload.getData().getAktivitetId());
      assertEquals(processvyUrl, rtfManuellRequestMessagePayload.getData().getProcessvyUrl());
      assertEquals(handlaggningInstanceBaseUrl, rtfManuellRequestMessagePayload.getData().getHandlaggningInstanceBaseUrl());

      responderRtfManuell.get(topicTimeout, TimeUnit.SECONDS);

      String bekraftaBeslutRequest = readKafkaRequestMessage(bekraftaBeslutRequestTopic, handlaggningId);
      System.out.println("Received bekraftaBeslutRequest: " + bekraftaBeslutRequest);
      RegelRequestMessagePayload bekraftaBeslutRequestMessagePayload = mapper.readValue(bekraftaBeslutRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, bekraftaBeslutRequestMessagePayload.getData().getHandlaggningId());
      assertEquals("8cde2355-aea5-4951-916f-08319b2f1e99", bekraftaBeslutRequestMessagePayload.getData().getAktivitetId());
      assertEquals(processvyUrl, bekraftaBeslutRequestMessagePayload.getData().getProcessvyUrl());
      assertEquals(handlaggningInstanceBaseUrl, bekraftaBeslutRequestMessagePayload.getData().getHandlaggningInstanceBaseUrl());

      responderBekraftaBeslut.get(topicTimeout, TimeUnit.SECONDS);

      String kommuniceringRequest = readKafkaRequestMessage(kommuniceringRequestTopic, handlaggningId);
      System.out.println("Received kommuniceringRequest: " + kommuniceringRequest);
      RegelRequestMessagePayload kommuniceringRequestMessagePayload = mapper.readValue(kommuniceringRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, kommuniceringRequestMessagePayload.getData().getHandlaggningId());
      assertEquals("50ad36b9-db3d-41ce-ab88-0c9493e1cdb9", kommuniceringRequestMessagePayload.getData().getAktivitetId());
      assertEquals(processvyUrl, kommuniceringRequestMessagePayload.getData().getProcessvyUrl());
      assertEquals(handlaggningInstanceBaseUrl, kommuniceringRequestMessagePayload.getData().getHandlaggningInstanceBaseUrl());

      responderKommunicering.get(topicTimeout, TimeUnit.SECONDS);

      String vahHandlaggningResponse = readKafkaRequestMessage(vahHandlaggningResponseTopic, handlaggningId);
      System.out.println("Received vahHandlaggningResponse: " + vahHandlaggningResponse);
      HandlaggningResponseMessagePayload handlaggningResponseMessagePayload = mapper.readValue(vahHandlaggningResponse,
            HandlaggningResponseMessagePayload.class);
      assertEquals(handlaggningId, handlaggningResponseMessagePayload.getData().getHandlaggningId());
      assertEquals("GODKÄND", handlaggningResponseMessagePayload.getData().getResultat());
   }

   @Test
   void testVahMaskinellJa() throws Exception
   {
      var handlaggningId = UUID.randomUUID().toString();
      System.out.println("Starting testVahMaskinellJa");

      CompletableFuture<Void> responderRtfMaskinell = startKafkaResponder(rtfMaskinellRequestTopic,
            rtfMaskinellResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderBekraftaBeslut = startKafkaResponder(bekraftaBeslutRequestTopic,
            bekraftaBeslutResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderKommunicering = startKafkaResponder(kommuniceringRequestTopic,
            kommuniceringResponseTopic, Utfall.JA, handlaggningId);

      sendVahHandlaggningRequest(handlaggningId, "A1");

      String rtfMaskinellRequest = readKafkaRequestMessage(rtfMaskinellRequestTopic, handlaggningId);
      System.out.println("Received rtfMaskinellRequest: " + rtfMaskinellRequest);
      RegelRequestMessagePayload maskinellPayload = mapper.readValue(rtfMaskinellRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, maskinellPayload.getData().getHandlaggningId());
      assertEquals("d4ab4820-68d9-41e0-abe1-cd8f9865d275", maskinellPayload.getData().getAktivitetId());

      responderRtfMaskinell.get(topicTimeout, TimeUnit.SECONDS);

      // Manuell is skipped — process goes directly to bekraftaBeslut
      String bekraftaBeslutRequest = readKafkaRequestMessage(bekraftaBeslutRequestTopic, handlaggningId);
      System.out.println("Received bekraftaBeslutRequest: " + bekraftaBeslutRequest);
      RegelRequestMessagePayload bekraftaPayload = mapper.readValue(bekraftaBeslutRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, bekraftaPayload.getData().getHandlaggningId());
      assertEquals("8cde2355-aea5-4951-916f-08319b2f1e99", bekraftaPayload.getData().getAktivitetId());

      responderBekraftaBeslut.get(topicTimeout, TimeUnit.SECONDS);

      String kommuniceringRequest = readKafkaRequestMessage(kommuniceringRequestTopic, handlaggningId);
      System.out.println("Received kommuniceringRequest: " + kommuniceringRequest);

      responderKommunicering.get(topicTimeout, TimeUnit.SECONDS);

      String vahHandlaggningResponse = readKafkaRequestMessage(vahHandlaggningResponseTopic, handlaggningId);
      System.out.println("Received vahHandlaggningResponse: " + vahHandlaggningResponse);
      HandlaggningResponseMessagePayload response = mapper.readValue(vahHandlaggningResponse,
            HandlaggningResponseMessagePayload.class);
      assertEquals(handlaggningId, response.getData().getHandlaggningId());
      assertEquals("GODKÄND", response.getData().getResultat());
   }

   /**
    * Verifies the "Komplettering" step inside rtf_manuell: it sends a request on the komplettering topic before the
    * ordinary manuell request, and when it gets back a non-error response, rtf_manuell simply continues with its
    * normal flow.
    */
   @Test
   void testVahManuellKomplettering() throws Exception
   {
      var handlaggningId = UUID.randomUUID().toString();
      System.out.println("Starting testVahManuellKomplettering");

      CompletableFuture<Void> responderRtfMaskinell = startKafkaResponder(rtfMaskinellRequestTopic,
            rtfMaskinellResponseTopic, Utfall.UTREDNING, handlaggningId);
      CompletableFuture<Void> responderRtfManuellKomplettering = startKafkaResponder(rtfManuellKompletteringRequestTopic,
            rtfManuellKompletteringResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderRtfManuell = startKafkaResponder(rtfManuellRequestTopic,
            rtfManuellResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderBekraftaBeslut = startKafkaResponder(bekraftaBeslutRequestTopic,
            bekraftaBeslutResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderKommunicering = startKafkaResponder(kommuniceringRequestTopic,
            kommuniceringResponseTopic, Utfall.JA, handlaggningId);

      sendVahHandlaggningRequest(handlaggningId, "A1");

      String rtfMaskinellRequest = readKafkaRequestMessage(rtfMaskinellRequestTopic, handlaggningId);
      System.out.println("Received rtfMaskinellRequest: " + rtfMaskinellRequest);
      responderRtfMaskinell.get(topicTimeout, TimeUnit.SECONDS);

      String rtfManuellKompletteringRequest = readKafkaRequestMessage(rtfManuellKompletteringRequestTopic, handlaggningId);
      System.out.println("Received rtfManuellKompletteringRequest: " + rtfManuellKompletteringRequest);
      RegelRequestMessagePayload kompletteringRequestPayload = mapper.readValue(rtfManuellKompletteringRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, kompletteringRequestPayload.getData().getHandlaggningId());

      responderRtfManuellKomplettering.get(topicTimeout, TimeUnit.SECONDS);

      String rtfManuellRequest = readKafkaRequestMessage(rtfManuellRequestTopic, handlaggningId);
      System.out.println("Received rtfManuellRequest: " + rtfManuellRequest);
      RegelRequestMessagePayload rtfManuellRequestMessagePayload = mapper.readValue(rtfManuellRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, rtfManuellRequestMessagePayload.getData().getHandlaggningId());
      assertEquals("c58dd666-b3c1-4a30-91b8-76c3495668c6", rtfManuellRequestMessagePayload.getData().getAktivitetId());
      assertEquals(processvyUrl, rtfManuellRequestMessagePayload.getData().getProcessvyUrl());

      responderRtfManuell.get(topicTimeout, TimeUnit.SECONDS);

      String bekraftaBeslutRequest = readKafkaRequestMessage(bekraftaBeslutRequestTopic, handlaggningId);
      System.out.println("Received bekraftaBeslutRequest: " + bekraftaBeslutRequest);
      responderBekraftaBeslut.get(topicTimeout, TimeUnit.SECONDS);

      String kommuniceringRequest = readKafkaRequestMessage(kommuniceringRequestTopic, handlaggningId);
      System.out.println("Received kommuniceringRequest: " + kommuniceringRequest);
      responderKommunicering.get(topicTimeout, TimeUnit.SECONDS);

      String vahHandlaggningResponse = readKafkaRequestMessage(vahHandlaggningResponseTopic, handlaggningId);
      System.out.println("Received vahHandlaggningResponse: " + vahHandlaggningResponse);
      HandlaggningResponseMessagePayload handlaggningResponseMessagePayload = mapper.readValue(vahHandlaggningResponse,
            HandlaggningResponseMessagePayload.class);
      assertEquals(handlaggningId, handlaggningResponseMessagePayload.getData().getHandlaggningId());
      assertEquals("GODKÄND", handlaggningResponseMessagePayload.getData().getResultat());
   }

   /**
    * Verifies that "Kommunicering" step returns "JA" response and send cancelled message before continuing on as
    * normal when step receives no response at all and the kommunicering timeout timer fires.
    */
   @Test
   void testVahKommuniceringTimeout() throws Exception
   {
      var handlaggningId = UUID.randomUUID().toString();
      System.out.println("Starting testVahManuellKommunicering");

      CompletableFuture<Void> responderRtfMaskinell = startKafkaResponder(rtfMaskinellRequestTopic,
            rtfMaskinellResponseTopic, Utfall.UTREDNING, handlaggningId);
      CompletableFuture<Void> responderRtfManuellKomplettering = startKafkaResponder(rtfManuellKompletteringRequestTopic,
            rtfManuellKompletteringResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderRtfManuell = startKafkaResponder(rtfManuellRequestTopic,
            rtfManuellResponseTopic, Utfall.JA, handlaggningId);
      CompletableFuture<Void> responderBekraftaBeslut = startKafkaResponder(bekraftaBeslutRequestTopic,
            bekraftaBeslutResponseTopic, Utfall.JA, handlaggningId);

      sendVahHandlaggningRequest(handlaggningId, "A1");

      String rtfMaskinellRequest = readKafkaRequestMessage(rtfMaskinellRequestTopic, handlaggningId);
      System.out.println("Received rtfMaskinellRequest: " + rtfMaskinellRequest);
      responderRtfMaskinell.get(topicTimeout, TimeUnit.SECONDS);

      String rtfManuellKompletteringRequest = readKafkaRequestMessage(rtfManuellKompletteringRequestTopic, handlaggningId);
      System.out.println("Received rtfManuellKompletteringRequest: " + rtfManuellKompletteringRequest);
      responderRtfManuellKomplettering.get(topicTimeout, TimeUnit.SECONDS);

      String rtfManuellRequest = readKafkaRequestMessage(rtfManuellRequestTopic, handlaggningId);
      System.out.println("Received rtfManuellRequest: " + rtfManuellRequest);
      responderRtfManuell.get(topicTimeout, TimeUnit.SECONDS);

      String bekraftaBeslutRequest = readKafkaRequestMessage(bekraftaBeslutRequestTopic, handlaggningId);
      System.out.println("Received bekraftaBeslutRequest: " + bekraftaBeslutRequest);
      responderBekraftaBeslut.get(topicTimeout, TimeUnit.SECONDS);

      String kommuniceringRequest = readKafkaRequestMessage(kommuniceringRequestTopic, handlaggningId);
      System.out.println("Received kommuniceringRequest: " + kommuniceringRequest);
      RegelRequestMessagePayload kommuniceringRequestPayload = mapper.readValue(kommuniceringRequest,
            RegelRequestMessagePayload.class);
      assertEquals(handlaggningId, kommuniceringRequestPayload.getData().getHandlaggningId());
      assertEquals("50ad36b9-db3d-41ce-ab88-0c9493e1cdb9", kommuniceringRequestPayload.getData().getAktivitetId());

      String kommuniceringCancelledRequest = readKafkaRequestMessage(kommuniceringCancelledTopic, handlaggningId);
      System.out.println("Received kommuniceringCancelledRequest: " + kommuniceringCancelledRequest);
      RegelOulCancelledMessagePayload kommuniceringCancelledMessagePayload = mapper.readValue(kommuniceringCancelledRequest,
            RegelOulCancelledMessagePayload.class);
      assertEquals(handlaggningId, kommuniceringCancelledMessagePayload.getData().getHandlaggningId());

      String vahHandlaggningResponse = readKafkaRequestMessage(vahHandlaggningResponseTopic, handlaggningId);
      System.out.println("Received vahHandlaggningResponse: " + vahHandlaggningResponse);
      HandlaggningResponseMessagePayload handlaggningResponseMessagePayload = mapper.readValue(vahHandlaggningResponse,
            HandlaggningResponseMessagePayload.class);
      assertEquals(handlaggningId, handlaggningResponseMessagePayload.getData().getHandlaggningId());
      assertEquals("GODKÄND", handlaggningResponseMessagePayload.getData().getResultat());
   }
}
