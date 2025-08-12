
async function signUp() {
    const fname = document.getElementById("fname").value;
    const lname = document.getElementById("lname").value;
    const email = document.getElementById("email").value;
    const pwd = document.getElementById("pwd").value;

    const user = {
        fname: fname,
        lname: lname,
        email: email,
        pwd: pwd
    };
        
    const userJson = JSON.stringify(user);

    console.log(userJson);

    const response = await fetch("SignUpController",{
        method:"POST",
        headers:{
            "Content-Type":"application/json"
        },
        body:userJson
    });
    
    if(response.ok){
        const responseTxt = await response.json();
        if(responseTxt.status){
            console.log("Registration Successfull");
            window.location = "verify-account.html";
        }else{
            console.log("Registration Unsuccessfull");
            console.log(responseTxt.message);
        }
    }else{
        console.log("Internal Server Issue");
    }                
}
