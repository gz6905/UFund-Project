import { Need } from "./need";

export interface User{
    username: string;
    password: string;
    role: string;
    basket: Need[];
}