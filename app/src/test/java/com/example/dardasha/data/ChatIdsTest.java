package com.example.dardasha.data;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ChatIdsTest {

    @Test
    public void bothSidesGetTheSameId() {
        assertEquals("ali_sara", ChatIds.of("ali", "sara"));
        assertEquals("ali_sara", ChatIds.of("sara", "ali"));
    }
}
