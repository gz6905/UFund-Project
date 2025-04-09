import { Need } from "./need";

export interface Bundle{
    name: string;
    needs: Need[];
    cost: number;
}