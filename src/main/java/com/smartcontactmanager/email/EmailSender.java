package com.smartcontactmanager.email;

public interface EmailSender {
	
	void sendemail(String to ,String subject,String message);
	
	void sendhtmlemail(String to ,String subject,String htmlcontent);

	void sendemail(String username, String subject, int otp);

}
