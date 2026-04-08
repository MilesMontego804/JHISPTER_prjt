package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class OrganisateurTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Organisateur getOrganisateurSample1() {
        return new Organisateur().id(1L).email("email1");
    }

    public static Organisateur getOrganisateurSample2() {
        return new Organisateur().id(2L).email("email2");
    }

    public static Organisateur getOrganisateurRandomSampleGenerator() {
        return new Organisateur().id(longCount.incrementAndGet()).email(UUID.randomUUID().toString());
    }
}
