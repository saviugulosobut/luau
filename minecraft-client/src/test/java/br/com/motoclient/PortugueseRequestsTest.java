package br.com.motoclient;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PortugueseRequestsTest {
    @Test void phrasesWithoutAccentsReachTheIntendedActionThroughTheRequestPipeline() {
        Map<String, VisionAction> examples = Map.ofEntries(
                Map.entry("agora eh dia", VisionAction.DAY),
                Map.entry("agora é dia", VisionAction.DAY),
                Map.entry("quero que seja de dia", VisionAction.DAY),
                Map.entry("quero que fique de noite", VisionAction.NIGHT),
                Map.entry("que chova", VisionAction.RAIN),
                Map.entry("quero que pare de chover", VisionAction.CLEAR),
                Map.entry("quero enxergar a noite", VisionAction.NIGHT_VISION),
                Map.entry("quero correr mais rapido", VisionAction.SPEED),
                Map.entry("quero que eu corra mais rapido", VisionAction.SPEED),
                Map.entry("quero que eu fique invisivel", VisionAction.INVISIBLE),
                Map.entry("quero recuperar vida", VisionAction.HEAL),
                Map.entry("quero regenerar vida", VisionAction.REGENERATION),
                Map.entry("quero pular mais alto", VisionAction.JUMP),
                Map.entry("quero ficar invisivel", VisionAction.INVISIBLE));
        for (var example : examples.entrySet()) {
            var request = VisionRequest.parse(example.getKey());
            assertEquals(VisionRequest.Kind.AUTO, request.kind(), example.getKey());
            assertNull(CloneOrder.parse(example.getKey()), example.getKey());
            assertEquals(example.getValue(), VisionAction.fromText(request.name()), example.getKey());
        }
    }

    @Test void doesNotTurnNegatedOrUnrelatedRequestsIntoActions() {
        for (String text : new String[]{"nao quero que seja dia", "nao eh dia", "nao quero chuva", "alguem me cure"}) {
            assertNull(CloneOrder.parse(text), text);
            assertNull(VisionAction.fromText(VisionRequest.parse(text).name()), text);
        }
    }

    @Test void understandsCommonIntroductionsAndCompoundNumbersWithoutAccents() {
        assertEquals(new VisionRequest(VisionRequest.Kind.ITEM, "tochas", 22),
                VisionRequest.parse("vc pode me de vinte e duas tochas, por favor!"));
        assertEquals(new VisionRequest(VisionRequest.Kind.ITEM, "diamantes", 31),
                VisionRequest.parse("quero que voce me de trinta e um diamantes"));
        assertEquals(new VisionRequest(VisionRequest.Kind.MOB, "lobos", 2),
                VisionRequest.parse("queria invoca dois lobos"));
        assertEquals(new VisionRequest(VisionRequest.Kind.ITEM, "tochas", 100),
                VisionRequest.parse("me de cem tochas"));
        assertFalse(VisionRequest.validCount(VisionRequest.parse("me de cem tochas").count(), 64));
    }

    @Test void protectsIdsAndRewritesOnlyCompleteWords() {
        assertEquals("minecraft:eh", ImaginationText.clean("minecraft:eh"));
        assertEquals("minecraft:vc_bloco", ImaginationText.clean("minecraft:vc_bloco"));
        assertEquals("perto e legal", ImaginationText.clean("perto eh legal"));
        assertEquals("feh estranho", ImaginationText.clean("feh estranho"));
    }

    @Test void cloneImperativesKeepTheirIntentAndTargets() {
        assertEquals(new CloneOrder.Request(CloneOrder.GUARD, ""), CloneOrder.parse("clone, me proteja"));
        assertEquals(new CloneOrder.Request(CloneOrder.FOLLOW, ""), CloneOrder.parse("clone me siga"));
        assertEquals(new CloneOrder.Request(CloneOrder.COLLECT, "diamantes"),
                CloneOrder.parse("mande um clone pra coletar os diamantes"));
        assertNull(CloneOrder.parse("clone nao me proteja"));
    }
}
