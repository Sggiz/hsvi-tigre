
import sys
import csv
import matplotlib.pyplot as plt

TYPE_INDEX = 4

def get_log_data(logs_path : str) -> [[str]]:
    logs = open(logs_path, "r")
    log_reader = csv.reader(logs, delimiter=',')
    data = [ log for log in log_reader ]
    logs.close()
    return data


def float_log_data(log_data, typ, data_index):
    return [ float(log[TYPE_INDEX + data_index])
             for log in log_data if log[TYPE_INDEX] == typ ]


def main():
    assert (len(sys.argv) == 2)

    logs_path = sys.argv[1]
    data = get_log_data(logs_path)

    #example_log = data[42]
    #print(example_log)

    epsilon = float_log_data(data, "HSVI-START", 1)[0]

    exploration_start = float_log_data(data, "HSVI-EXPLORATION", -1)[0]

    exploration_time = float_log_data(data, "HSVI-EXPLORATION", -1)
    exploration_delta = [(t - exploration_start)*1e-6 for t in exploration_time]
    exploration_iter = float_log_data(data, "HSVI-EXPLORATION", 1)
    exploration_width = float_log_data(data, "HSVI-EXPLORATION", 2)

    fig, axs = plt.subplots(2,2, layout="constrained", sharex='col', sharey='row')
    fig.suptitle(f"HSVI - successive explorations for $\\varepsilon$={epsilon}",
                 fontsize=16)
    fig.supylabel("Value width at $b_0$")
    axs[0,0].set_ylabel("linear scale")
    axs[1,0].set_ylabel("log scale")
    axs[1,0].set_xlabel("iteration")
    axs[1,1].set_xlabel("time (ms)")

    for k in range(4):
        row, col = k//2, k%2
        ax = axs[row,col]
        y = exploration_width
        # Function of iterations or of time
        if col == 0:
            x = exploration_iter
        else:
            x = exploration_delta
        # Linear or log scale
        if row == 0:
            ax.plot(x, y)
            ax.grid()
        else:
            ax.semilogy(x, y)
            ax.grid()
        # epsilon
        ax.axhline(y=epsilon, color='r', linestyle='--', alpha=0.5)


    plt.show()


main()
