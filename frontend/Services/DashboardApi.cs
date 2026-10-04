using System.Net.Http.Json;
using LpgMonitor.Client.Models;

namespace LpgMonitor.Client.Services;

public sealed class DashboardApi(HttpClient httpClient)
{
    public async Task<DashboardSnapshot> GetDashboardAsync(CancellationToken cancellationToken = default)
    {
        var snapshot = await httpClient.GetFromJsonAsync<DashboardSnapshot>("api/dashboard", cancellationToken);
        return snapshot ?? throw new InvalidOperationException("The Java API returned an empty dashboard response.");
    }
}
