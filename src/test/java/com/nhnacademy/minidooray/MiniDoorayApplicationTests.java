package com.nhnacademy.minidooray;

import com.nhnacademy.minidooray.config.SecurityConfig;
import com.nhnacademy.minidooray.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;

import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {SecurityConfig.class, UserRepository.class})
class MiniDoorayApplicationTests {


    @Test
    public void aaa(){

    }

}
