package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SondageTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Sondage getSondageSample1() {
        return new Sondage().id(1L).nom("nom1").description("description1");
    }

    public static Sondage getSondageSample2() {
        return new Sondage().id(2L).nom("nom2").description("description2");
    }

    public static Sondage getSondageRandomSampleGenerator() {
        return new Sondage().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString()).description(UUID.randomUUID().toString());
    }
}
