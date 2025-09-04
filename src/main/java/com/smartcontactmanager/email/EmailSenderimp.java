package com.smartcontactmanager.email;

import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailSenderimp implements EmailSender{

	@Autowired
	private JavaMailSender mailseneder;
	@Override
	public void sendemail(String to, String subject, String message) 
	{
		SimpleMailMessage m=new SimpleMailMessage();
		m.setTo(to);
		m.setSubject(subject);
		m.setText(message);
		mailseneder.send(m);
	}

	@Override
	public void sendhtmlemail(String to, String subject, String htmlcontent) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void sendemail(String username, String subject, int otp) {
		SimpleMailMessage m=new SimpleMailMessage();
		m.setTo("");
		m.setSubject(subject);
		m.setText("");
		mailseneder.send(m);
	}

}
