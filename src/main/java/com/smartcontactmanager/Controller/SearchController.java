package com.smartcontactmanager.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.smartcontactmanager.dao.ContactRepository;
import com.smartcontactmanager.dao.Repository;
import com.smartcontactmanager.entity.Contact;
import com.smartcontactmanager.entity.User;

@RestController
public class SearchController 
{
	@Autowired
	private Repository userrepo;
	
	@Autowired
	private ContactRepository contactrepo;
	
//	search handler 
	@GetMapping("/search/{query}")
	public ResponseEntity<?> search(@PathVariable("query") String query,Principal principal)
	{
		System.out.println(query);
		User user=userrepo.getuserbyusername(principal.getName());
		
	List<Contact> contacts=this.contactrepo.findByNameContainingAndUser(query, user);
	
		return ResponseEntity.ok(contacts);
	}

}
