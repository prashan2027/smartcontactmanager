package com.smartcontactmanager.Controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcontactmanager.dao.ContactRepository;
import com.smartcontactmanager.dao.Repository;
import com.smartcontactmanager.entity.Contact;
import com.smartcontactmanager.entity.User;
import com.smartcontactmanager.helper.helper;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.websocket.Session;

@Controller
@RequestMapping("/user")
public class usercontroller
{
	@Autowired
	private Repository repo;
	
	@Autowired
	private ContactRepository crepo;
	
	@Autowired
	private BCryptPasswordEncoder passwordEncode;
	
	@ModelAttribute
	public void addcommon(Model model,Principal principal)
	{
		String name=principal.getName();
//		System.out.println(name);
		
		User user=repo.getuserbyusername(name);
//		System.out.println(user);
		
		model.addAttribute("user", user);
	}

	@RequestMapping("/index")
	public String dashboard(Model model,Principal principal)
	{
		model.addAttribute("title","user-dashboard");
		return "normal/user_dashboard";
	}
	
//	this handler for add contacts
	
	@RequestMapping("/add-contact")
	public String openaddcontact(Model model)
	{
		model.addAttribute("title","add contacts");
		model.addAttribute("contact",new Contact());
		return "normal/add_contact_form";
	}
	
	@RequestMapping("/adding-contact")
	public String addingcontact(@Valid@ModelAttribute("contact") Contact contact,BindingResult result,@RequestParam("profileimage") MultipartFile file,Model model,HttpSession session,Principal principal,RedirectAttributes redirect)
	{
	
		try {
			if(result.hasErrors())
			{
				throw new Exception();
			}
			String name=principal.getName();
		
			User user=repo.getuserbyusername(name);
			
			if(file.isEmpty())
			{
				contact.setImage("contact.png");
			}
			
			else {
				
				contact.setImage(file.getOriginalFilename());	
			File savefile=	new ClassPathResource("static/image").getFile();
	Path path=Paths.get(savefile.getAbsolutePath()+File.separator+file.getOriginalFilename());
			Files.copy(file.getInputStream(),path,StandardCopyOption.REPLACE_EXISTING);
			}
			
			contact.setUser(user);
			
			user.getContacts().add(contact);
			
			User saveduser=repo.save(user);
//			System.out.println(saveduser);
			
			model.addAttribute("contact",new Contact());
			
			session.setAttribute("message", new helper("successfully added contact!!Add More","alert-success"));
			redirect.addFlashAttribute("message", new helper("successfully added contact !! Add More","alert-success"));

			
			return "redirect:/user/add-contact";
		} catch (Exception e) {
			
			model.addAttribute("contact", contact);
			session.setAttribute("message",new helper("something went wrong","alert-danger"));
			redirect.addFlashAttribute("message", new helper("something went wrong","alert-danger"));
			return "redirect:/user/add-contact";
		}
	}
	@GetMapping("/show_contact/{page}")
	public String showContacts(@PathVariable("page")Integer page,Model model, Principal principal) {
	    String username = principal.getName();

	    // Get current user from username
	    User user = this.repo.getuserbyusername(username);
	   

	 Pageable pageble=  PageRequest.of(page,5);
	    
	    // Get list of contacts for this user
	    Page<Contact> contacts = this.crepo.findcontactByUser(user.getId(),pageble);

        model.addAttribute("currentpage", page);
        model.addAttribute("totalpage", contacts.getTotalPages());
	    model.addAttribute("contacts", contacts);
	    return "normal/show_contact";  // This should match your Thymeleaf file path
	}
	
//	showing single contact
	@RequestMapping("{c_id}/contact")
	public String singlecontact(@PathVariable("c_id") Integer c_id,Model m,Principal p)
	{
		Contact contact=crepo.getById(c_id);
		String name=p.getName();
		User user=repo.getuserbyusername(name);
		
		if(user.getId()==contact.getUser().getId())
			m.addAttribute("contact", contact);
		
			return "normal/contact";
	}

//	delete contact
	@RequestMapping("/delete/{c_id}")
	public String deletecontactbyid(@PathVariable("c_id") Integer c_id,Principal p,HttpSession s)
	{
		String name=p.getName();
		User user=repo.getuserbyusername(name);
		
	Optional<Contact> contact=this.crepo.findById(c_id);
	Contact c=contact.get();
	 c.setUser(null);
	this.crepo.delete(c);	
  
   
     s.setAttribute("message",new helper("deleted successfully!!","alert-success"));
		return "redirect:/user/show_contact/0";
	}
	
//	update contact
	@RequestMapping("/update/{c_id}")
	public String updatecontact(@PathVariable("c_id")Integer c_id,Model m,HttpSession session)
	{
	Contact	contact=crepo.getById(c_id);
	m.addAttribute("contact", contact);
	session.setAttribute("message",new helper("welcome","alert-success"));
		return "normal/update";
	}
//	handler for updating contacts 
	@RequestMapping("/updating-contact")
	public String updatingcontact(@ModelAttribute("contact")Contact contact,@RequestParam("profileimage")MultipartFile file,Model m,HttpSession session,Principal p)
	{
		try {
			
//			user selected a new image or file
			if(!file.isEmpty())
			{
//				steps to handle multipart media like images , files, pictures
				
//				step :1 set the image name only in data base
				contact.setImage(file.getOriginalFilename());
				
//				step 2:
				File savefile=new ClassPathResource("static/image").getFile();
//				step : 3
				Path path=Paths.get(savefile.getAbsolutePath()+File.separator+file.getOriginalFilename());
//				step : 4
				Files.copy(file.getInputStream(), path,StandardCopyOption.REPLACE_EXISTING);
				
			}
			else {
				contact.setImage("contact.png");
			}
			User user=this.repo.getuserbyusername(p.getName());
			contact.setUser(user);
			contact.getUser();
			
			this.crepo.save(contact);
			session.setAttribute("message",new helper("updated successfully","alert-success"));
			
		} catch (Exception e) {
			// TODO: handle exception
		}
		return "redirect:/user/show_contact/0";
	}
	
//	handler for profile
	@RequestMapping("/profile")
	public String profile(Model m,Principal p)
	{
		String name=p.getName();
		User user=repo.getuserbyusername(name);
		System.out.println(user.getName());
		System.out.println(user.getImageurl());
		m.addAttribute("user", user);
		return "normal/profile";
	}
	
//	handler for settings
	@RequestMapping("/setting")
	public String setting()
	{
		return "normal/setting";
	}
	
	//handler to change password;
	@RequestMapping("/change_password")
	public String password(@RequestParam("oldpassword") String oldpassword,@RequestParam("newpassword") String newpassword,Principal principal,HttpSession session)
	{
		
	User user=repo.getuserbyusername(principal.getName());
	System.out.println(	user.getPassword());

	if(this.passwordEncode.matches(user.getPassword(), oldpassword))
	{
		user.setPassword(this.passwordEncode.encode(newpassword));
		User saveduser=repo.save(user);
		session.setAttribute("message",new helper("change successfully","alert-success"));
		return"redirect:/user/setting";
	}
	else {
	session.setAttribute("message",new helper("something went wrong!","alert-danger"));
	return"redirect:/user/setting"; 
	}
	}
	


}
