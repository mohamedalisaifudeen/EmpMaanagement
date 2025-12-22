package com.Assignment.Assignment.controller;

import com.Assignment.Assignment.Config.CustomUserDetails;
import com.Assignment.Assignment.model.*;
import com.Assignment.Assignment.repo.UserRepo;
import com.Assignment.Assignment.service.CustomUserDetailsService;
import com.Assignment.Assignment.service.EmployeeService;
import com.Assignment.Assignment.service.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private CustomUserDetailsService customUserDetailsService;


    @PostMapping("/addEmployee")
    public Employee addEmployee(@RequestBody Employee employee){
        System.out.println("The data is: "+employee.getAddress()
                +" "+
                employee.getNic()
                +" "+employee.getDesignation()+
                " "+employee.getGender());

        return employeeService.addEmployee(employee);
    }

    @PostMapping("/deleteEmp")
    public ResponseEntity<Void> deleteEmployee(@RequestBody Map<String,Integer> data){
        employeeService.deleteEmp(data.get("id"));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/flterEmployee")
    public List<Employee> filterEmployee(@RequestBody FlterData flterData){
        System.out.println("The data that we got are"+flterData.getCode()+" "+flterData.getNic());
        return employeeService.getFltEmployee(flterData);
    }



    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request){
        if(userRepo.getUserByUsername(request.getUsername())!=null){
            throw new RuntimeException("User already exits error");
        }
        User user=new User();
        user.setUsernme(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoleType("ADMIN");

        userRepo.save(user);
        return "Registered successfully";
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request){
        Authentication authentication=authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        CustomUserDetails userDetails=(CustomUserDetails) authentication.getPrincipal();
        String jwtToken=jwtService.generateToken(userDetails);
        String refreshToken=jwtService.generateRefreshToken(userDetails);
        HashMap<String,String> map=new HashMap<>();
        map.put("Access token is",jwtToken);
        map.put("Refresh token is",refreshToken);

        return ResponseEntity.ok(map);
    }

    @PostMapping("/refreshToken")
    public ResponseEntity<Object> refreshToken(@RequestBody Map<String,String> refreshTkn){
        String refresh=refreshTkn.get("refreshTkn");

        if(refresh==null){
            return ResponseEntity.badRequest().build();
        }
        try{
            if(!jwtService.isRefreshToken(refresh)){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            String username=jwtService.extractUsername(refresh);
            UserDetails user= customUserDetailsService.loadUserByUsername(username);
            String newAccessToken=jwtService.generateToken(user);
            Map<String,String> result=new HashMap<>();
            result.put("new Access token",newAccessToken);
            System.out.println("New access token is: "+newAccessToken);
            return ResponseEntity.ok(result);


        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

    }

    @PostMapping("/viewEmployee")
    public Employee ViewEmployee(@RequestBody Map<String,Integer> empId){
        return employeeService.findEmployeeById(empId.get("id"));
    }

    @PostMapping("employee/pdf")
    public ResponseEntity<byte[]> downloadPdf(@RequestBody Map<String,Integer> id) throws Exception {
        byte[] pdf=employeeService.generateEmployeeReport(id.get("id"));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Employee_"+id.get("id")+".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
    @GetMapping("/allEmployees")
    public List<Employee> getAllEmployees(){
        System.out.println("Called");

        return employeeService.findAllEmployee();
    }

    @GetMapping("/GetEmployeeCount")
    public Map<String,Long> getEmployeeCount(){
        return employeeService.getEmployeeCount();
    }

}
