package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import jakarta.persistence.GeneratedValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins="*")
public class UserController
{
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Successfully Registered";
    }
    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user=userRepo.findByUsername(u.getUsername());
        if(user==null)
        {
            return "User Not Found";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Invalid Password";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Invalid Role";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user=userRepo.findById(id).orElseThrow(()->new RuntimeException("User Not Found"));
        DisplayDto displayDto=new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user=userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("User not Found"));
         if(obj.getKey().equalsIgnoreCase("name"))
         {
             if(obj.getValue().equalsIgnoreCase(user.getName())) return "Name cannot be same";
             user.setName(obj.getValue());
         }

         if(obj.getKey().equalsIgnoreCase("password"))
         {
             if(obj.getValue().equalsIgnoreCase(user.getPassword())) return "Password cannot be same";
             user.setPassword(obj.getValue());

         }

         if(obj.getKey().equalsIgnoreCase("email"))
         {
             if(obj.getValue().equalsIgnoreCase(user.getEmail())) return "Email cannot be same";
             User user1=userRepo.findByEmail(obj.getValue());
             if(user1!=null) return "Email already exist";
             user.setEmail(obj.getValue());

         }

         userRepo.save(user);

         return "Updated Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String adduser(@RequestBody User user, @PathVariable int adminId)
    {
        History h1=new History();
        h1.setDescription("Admin"+adminId+" created User "+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);

        Transactions t=new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Amount"+user.getBalance()+"Successfully Deposited");
        t.setUserId(user.getId());
        transactionRepo.save(t);
        return "User added Successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUser(@RequestParam String sortBy,@RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort=Sort.by(sortBy).descending();
        }
        else
        {
            sort=Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search(@PathVariable String keyword,String role)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRoleNot(keyword,"admin");
    }

    @GetMapping ("/histories{id}")
    public List<History> giveHistory()
    {
        return historyRepo.findAll();
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String deleteUser (@PathVariable int userId,@PathVariable int adminId)
    {
         User user= userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
         if(user.getBalance()>0)
         {
             return "Please empty account to delete";
         }
         History h1= new History();
         h1.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
         historyRepo.save(h1);
         userRepo.delete(user);

         return "User delete successfully";
    }
}
