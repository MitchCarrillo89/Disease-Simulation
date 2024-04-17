Disease Simulation Project 4

Team Members: Caroline Teng & Mitchell Carrillo

Email: chteng1@unm.edu , mcarrillo71@unm.edu

Spring Semester 2024

This README file explains the concept of the overall project with other detail of how 
a user should use this program

# Disease Simulation

## Description
Disease Simulation is a project that simulates the spread of a contagious disease within a virtual population of agents in a defined area.  
The simulation begins with a set number of infected agents, as specified in the configuration file, and other agents who are either vulnerable to the disease or immune.  
The agents move randomly throughout the area, and if a vulnerable agent comes within the exposure distance of an infected agent, the vulnerable agent becomes infected.

The simulation includes an incubation period, which is the time between when an agent becomes infected and when they start showing symptoms.  
After the incubation period, infected agents enter the sickness state, where they can either recover from the disease or succumb to it.  
If an agent cannot recover, they will die.  
Recovered agents develop immunity, which prevents them from being infected again.

A graphical display tracks the number of sick, immune, and vulnerable agents over time, providing insight into the progression of the disease.  
The simulation also logs when agents become infected, recover, or die from the disease.  
The simulation ends when there are no more sick agents or no more infected agents to spread the disease.  
In the worst-case scenario, all agents may die.  
Users can restart the simulation and save/load a config file from the resources directory to generate a new scenario.

## How to Run
The program requires the name of the configuration file as a command-line arg in order to be run. Without the arg, the program
cannot be run. This project offers one file: `standard_disease.txt` to run the program initially. 
Please specify the command line prompt as the following: 

**java -jar chteng1_mcarrilo71_disease_sim.jar standard_disease.txt**

If you create custom configuration files via the save button, please use the load button in the application rather than running
the new file through the command line. Running new files through the command line will not work.

## Configuration
Users can adjust the following parameters in a configuration file to customize the simulation:

- **Dimensions of Simulation Area:** Specifies the width and height of the virtual area where agents move.
- **Exposure Distance:** The maximum distance within which the disease can spread from an infected agent to a vulnerable agent.
- **Incubation Period:** The duration (in time steps or real time) between when an agent becomes infected and when they start exhibiting symptoms.
- **Sickness Time:** The amount of time an agent remains sick before either recovering or dying.
- **Recovery Probability:** The likelihood (as a percentage) that an agent will recover from the disease once infected.
- **Number of Total Agents:** The total amount of agents to simulate in the program.
- **Initial Number of Sick Agents:** The starting number of agents that are infected at the beginning of the simulation.
- **Initial Number of Immune Agents:** The starting number of agents that are immune at the beginning of the simulation.


## How to Use the Configuration File
The configuration file is a crucial part of customizing the Disease Simulation to your desired parameters.  
The configuration file is a simple text file that allows you to set various simulation parameters. If no values are 
specified to certain parameter(s), the file defaults to the base values as stated in the Lab  4 pdf.
Here are the basic instructions for setting up the configuration file:

- **File Format:** The configuration file is a plain text file (e.g., `config.txt`) containing key-value pairs.  
  Each line in the file should specify its value. Keep in mind, the configuration file parameters are order-specific. 

- **Parameters:** Include the following parameters in your configuration file:
    - `Dimensions of Simulation Area:` Specify the width and height of the simulation area.
    - `Exposure Distance:` Specify the maximum distance within which the disease can spread from an infected agent to a vulnerable agent.
    - `Incubation Period:` Specify the incubation period (in time steps or real time) between when an agent becomes infected and when they show symptoms.
    - `Sickness Time:` Specify how long an agent remains sick before recovering or dying.
    - `Recovery Probability:` Specify the likelihood (as a percentage) that an agent will recover from the disease once infected.
    - `Number of Total Agents:` Specify the total number of agents to simulate.
    - `Initial Number of Sick Agents:` Specify the starting number of agents that are infected at the beginning of the simulation.
    - `Initial Number of Immune Agents:` Specify the starting number of agents that are immune at the beginning of the simulation.

- **Example Configuration:**
    ```
    100 100
    25
    3
    5
    0.80
    25
    10
    1
    ```

- **How to Use:** Save your configuration file with the desired parameters in the resources directory of the project.  
  When you run the simulation, the application will read the configuration file and use the specified values to set up the simulation.

By customizing these parameters in the configuration file, you can create a variety of simulation scenarios and observe different outcomes.  
Be sure to experiment with different values to see how they impact the behavior of the simulation.

## Implemented Features
- [ ] Log of events that show the history of the simulation in the GUI
- [ ] Agents over Time graph representing the progress of illness during the simulation
- [ ] Allow agents to move from initial position. This is a regular bounce movement and is always enabled. Cannot be specified
in the configuration file.
- [ ] Rerun simulation with the same configuration file settings but offer different results
- [ ] Specify initial immune agents in the configuration file for the simulation
- [ ] Allow users to customize the configuration file in the display and save the new settings
- [ ] Allow users to load in any configuration file to simulate


## Bugs and Other Issues
Below is the list of tasks that we need to finish or the bugs within the simulation that could not be fixed:

- [ ] Resizing the window while the simulation is playing causes the simulation to move at a faster pace. Of course, this
  stops happening when the window stops being resized. This may(?) also happen when running a new simulation using the load button.
- [ ] Sometimes, when running the simulation, one or more agent(s) may remain in the sick state. If this occurs, try restarting
  the simulation. More often than not, restarting will fix this problem.