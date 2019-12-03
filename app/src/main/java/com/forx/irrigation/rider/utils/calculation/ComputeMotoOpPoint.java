package com.forx.irrigation.rider.utils.calculation;

import com.forx.irrigation.rider.models.DataPoint;
import com.forx.irrigation.rider.models.MotoOpPoint;

import java.util.ArrayList;

public class ComputeMotoOpPoint {

    static int computeServiceTime(ArrayList<DataPoint> dataPoints, double dt) {
        int minRPM = 1200;
        ArrayList<Boolean> seg = new ArrayList<>();


        for (DataPoint dataPoint : dataPoints) {
            if (dataPoint.getRpm() >= minRPM) {
                seg.add(true);
            } else {
                seg.add(false);
            }
        }


        int segSum = 0;
        for (Boolean segValue : seg) {
            if (segValue) {
                segSum++;
            }
        }

//        boolean seg = RPM >= minRPM;
        return (int) (segSum * dt);
    }

    public static MotoOpPoint computeMotoOpPoint(int RPM, int n_layflat, int z) {
//   #% computeMotoOpPoint Computes Fuel Consumption Rate and water flow rate
//    #   Using an Analytic Multi-Variable Function
//    #%   Input:  RPM (int)
//    #%           Number of Lay-Flat Sections (30 m/section)
//    #%           Total Elevation (Hydrostatic Head) [m]
//    #%   Output:
//    #%           Fuel Consumption Rate [L/min]
//    #            Water Flow Rate [L/min]
//    #
//    #%% input checking
        if (RPM < 1100) {
            return new MotoOpPoint(0, 0);
        }

//          #%% Constant Coefficients
//    #%%% Pump Curve
//    #% TH = A*Q^2 + B*Q + C
//    #% A = a1,   B = b1*RPM + b2,   C = c1*RPM^2 + c2*RPM + c3
        double a_TH_1 = -0.00180000000000000;
        double b_TH_1 = 1.51240521907913e-05;
        double b_TH_2 = 0.0246768765032796;
        double c_TH_1 = 2.33814232934018e-06;
        double c_TH_2 = -0.00122910790190579;
        double c_TH_3 = 1.72182697071647;

//          #%%% Fuel Curve
//    #% FC = B*Q + C
//    #% B = b1*RPM + b2,   C = c1*RPM^2 + c2*RPM + c3
        double b_fc_1 = 5.06100746345071e-09;
        double b_fc_2 = -7.08395060063374e-06;
        double b_fc_3 = 0.0103807594163723;
        double c_fc_1 = 3.98331407675321e-07;
        double c_fc_2 = -0.000280838899465205;
        double c_fc_3 = 1.16506969805284;

//            #%%% System Curve
//    #% TH = A*Q^2 + B*Q + Z
//    #% A = a1*L + a2,   B = b1*L + b2
        double a_Sys_1 = 2.0610e-05;
        double a_Sys_2 = 0.0024;
        double b_Sys_1 = 2.5375e-04;
        double b_Sys_2 = 0.0165;
////
////   #%% Equation
//        double Q = (-((b_Sys_1 * n_layflat * 30 + b_Sys_2) - (b_TH_1 * RPM + b_TH_2)) + Math.sqrt((b_Sys_1 * n_layflat * 30 + b_Sys_2) - Math.pow((b_TH_1 * RPM + b_TH_2), 2) - 4 * ((a_Sys_1 * n_layflat * 30 + a_Sys_2) - (a_TH_1)) * ((z * 1.4171) - (c_TH_1 * Math.pow(RPM, 2) + c_TH_2 * RPM + c_TH_3)))) / (2 * ((a_Sys_1 * n_layflat * 30 + a_Sys_2) - (a_TH_1)));
//
//// # compute motorcycle fuel rate
//        double FC = (b_fc_1 * RPM + b_fc_2) * Q + (Math.pow((c_fc_1 * RPM), 2) + c_fc_2 * RPM + c_fc_3);

//           # compute water flow rate
        double Q = (-((b_Sys_1 * n_layflat * 30 + b_Sys_2) - (b_TH_1 * RPM + b_TH_2)) + Math.sqrt(Math.pow(((b_Sys_1 * n_layflat * 30 + b_Sys_2) - (b_TH_1 * RPM + b_TH_2)), 2) - 4 * ((a_Sys_1 * n_layflat * 30 + a_Sys_2) - (a_TH_1)) * ((z * 1.4171) - (c_TH_1 * Math.pow(RPM, 2) + c_TH_2 * RPM + c_TH_3)))) / (2 * ((a_Sys_1 * n_layflat * 30 + a_Sys_2) - (a_TH_1)));

//    # compute motorcycle fuel rate
        double FC = (b_fc_1 * Math.pow(RPM, 2) + b_fc_2 * RPM + b_fc_3) * Q + (c_fc_1 * Math.pow(RPM, 2) + c_fc_2 * RPM + c_fc_3);

//    # convert
//    # fuel ml/min to L/min
//    # water gallons/min to L/min
        return new MotoOpPoint(FC / 1000, Q * 3.78541);
    }
}
