package com.smartcontactmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.smartcontactmanager.email.EmailSenderimp;

@SpringBootTest
class SmartcontactmanagerApplicationTests {
 
	@Autowired
	private EmailSenderimp email;
	@Test
	void contextLoads() {
		email.sendemail("prashantbhusnar05@gmail.com","keep it up bro","you can do it");
	}

}
