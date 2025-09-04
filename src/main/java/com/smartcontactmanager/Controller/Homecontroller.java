package com.smartcontactmanager.Controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.smartcontactmanager.dao.Repository;
import com.smartcontactmanager.email.EmailSender;
import com.smartcontactmanager.entity.User;
import com.smartcontactmanager.helper.helper;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class Homecontroller 
{
	
	@Autowired
	private EmailSender mail;
	
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	
	@Autowired
	private Repository repo;
	
	@RequestMapping("/home")
	public String home()
	{
		
		return "home";
	}
	
	@RequestMapping("/signup")
	public String signup(Model m)
	{
		m.addAttribute("user",new User());
		return "signup";
	}
	@RequestMapping("/about")
	public String about()
	{
		return "about";
	}
	
	@RequestMapping(value="/do_register",method=RequestMethod.POST)
	public String register(@Valid @ModelAttribute("user")User user,BindingResult result,
			@RequestParam(value ="agreement",defaultValue = "false")boolean agreement,Model model,HttpSession session,@RequestParam("image")MultipartFile file)
	{
		try {
			if(!agreement)
			{
				System.out.println("you are not agreed the terms and conditions");
				throw new Exception("you not agreed the terms and condition");
			}
			if(result.hasErrors())
			{
				System.out.println("result"+result);
				model.addAttribute("user",user);
				return "signup";
			}
			
			
			user.setEnabled(true);
			
			
			user.setRole("ROLE_user");
			
			if(!file.isEmpty())
			{
				user.setImageurl(file.getOriginalFilename());	
				File savefile=	new ClassPathResource("static/image").getFile();
		Path path=Paths.get(savefile.getAbsolutePath()+File.separator+file.getOriginalFilename());
				Files.copy(file.getInputStream(),path,StandardCopyOption.REPLACE_EXISTING);
			}
			else
			{
			user.setImageurl("prashant_photo.png");
			}
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			
			User saveduser=repo.save(user);
			
		System.out.println(saveduser);
			
			model.addAttribute("user",new User());
			
			session.setAttribute("message",new helper("successfully Registered","alert-success"));
			
			return "signin";
			
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("user",user);
			session.setAttribute("message",new helper("sometthing went wrong","alert-danger"));
			return "signup";
		}
		
	}
	
	@RequestMapping("/signin")
	public String signin()
	{
		return "login";
	}
//	handler for forgat password
	@RequestMapping("/forgot_password")
	public String forgot()
	{
		return "forgot_password";
		
	}
	
//	handler for processing OTP
	@PostMapping("/verify")
	public String OTP(@RequestParam("username") String username,HttpSession session)
	{
		User user=repo.getuserbyusername(username);
		
		
		
		if(user!=null)
		{
			Random random=new Random(111111);
			int otp=random.nextInt(999999);
			System.out.println(otp);
			
			mail.sendemail(username,"OTP",""+otp+"");
			
		    session.setAttribute("message",new helper("OTP send to Your email","alert-success"));
		    session.setAttribute("myotp",otp);
		    session.setAttribute("user",user);
			return "OTP";
		}
		else
		{
		    session.setAttribute("message",new helper("user not found ","alert-danger"));

			return "redirect:/forgot_password";
		}
	}
	
//	OTP-checker 
	@PostMapping("/OTP-check")
	public String check(@RequestParam("OTP")int OTP,HttpSession session)
	{
		int  dotp=(int)session.getAttribute("myotp");
		
		if(OTP==dotp)return "addnewpassword";
		else {
			session.setAttribute("message",new helper("check your email","alert-danger"));
			return "redirect:/OTP-check";
		}
		
	}
	
	@PostMapping("/addnewpassword")
	public String newpassword(@RequestParam("newpassword")String newpassword,@RequestParam("samepassword")int samepassword,HttpSession session)
	{
		User user =(User) session.getAttribute("user");
		user.setPassword(newpassword);
		repo.save(user);
		
		return"login";
	}

}
