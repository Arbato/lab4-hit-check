import "../css/WelcomePage.css";

import {InputText} from 'primereact/inputtext';
import 'primeicons/primeicons.css';
import {useState} from "react";
import {Button} from "primereact/button";
import axios from "axios";


function WelcomePage() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    function registerUser(event) {
        event.preventDefault();

        axios.post('/users/addUser', {username, password})
            .then(({data}) => {
                if (data.result === "success") {
                    sessionStorage.setItem("username", username);
                    sessionStorage.setItem("password", password);
                    window.location.href = "/mainPage";
                } else {
                    alert("A user with such name already exists.");
                }
            })
            .catch(error => alert(error));
    }

    function checkUser(event) {
        event.preventDefault();

        axios.post('/users/checkUser', {username, password})
            .then(({data}) => {
                if (data.result === "success") {
                    sessionStorage.setItem("username", username);
                    sessionStorage.setItem("password", password);
                    window.location.href = "/mainPage";
                } else {
                    alert("No such user found.\nPlease, check correctness of your username and password.");
                }
            })
            .catch(error => alert(error));
    }

    return (
        <div className="WelcomePage">
            <div className="Header">
                Hit Check
            </div>
            <div className="subtitle">
                Ксения Арбатова · P3233 · вариант 345
            </div>
            <form className="welcomeForm" onSubmit={checkUser}>
                <div className="form-fields">
                    <span className="p-input-icon-right">
                        <InputText placeholder="Username" value={username}
                                   onChange={(e) => setUsername(e.target.value)}/>
                        <i className="pi pi-user"/>
                    </span>
                    <span className="p-input-icon-right">
                        <InputText keyfilter={/[^s]/} type="password" placeholder="Password" value={password}
                                   onChange={(e) => setPassword(e.target.value)}/>
                        <i className="pi pi-key"/>
                    </span>
                </div>
                <div className="form-buttons">
                    <Button onClick={checkUser}>Sign in</Button>
                    <Button onClick={registerUser} className="p-button-outlined">Register</Button>
                </div>
            </form>
            <div className="footer">
                ITMO · web programming lab #4
            </div>
        </div>
    );
}

export default WelcomePage;
