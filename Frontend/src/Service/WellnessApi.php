<?php

namespace App\Service;

use Symfony\Component\DependencyInjection\Attribute\Autowire;
use Symfony\Contracts\HttpClient\Exception\TransportExceptionInterface;
use Symfony\Contracts\HttpClient\HttpClientInterface;

final class WellnessApi
{
    public function __construct(
        private readonly HttpClientInterface $http,
        #[Autowire('%env(WELLNESS_API_URL)%')] private readonly string $baseUrl,
        #[Autowire('%env(WELLNESS_API_USER_ID)%')] private readonly string $userId,
    ) {
    }

    /** @return array<mixed> */
    public function request(string $method, string $path, array $options = []): array
    {
        $options['headers'] = array_merge($options['headers'] ?? [], ['X-User-Id' => $this->userId]);

        try {
            $response = $this->http->request($method, rtrim($this->baseUrl, '/').'/api/bien-etre'. $path, $options);
            $status = $response->getStatusCode();
            $data = $status === 204 ? [] : $response->toArray(false);

            if ($status >= 400) {
                $detail = $data['detail'] ?? $data['message'] ?? 'Le backend a refusé la requête.';
                throw new WellnessApiException((string) $detail, $status);
            }

            return $data;
        } catch (TransportExceptionInterface $exception) {
            throw new WellnessApiException('Le backend Spring Boot est inaccessible. Vérifiez qu’il tourne sur le port 8086.', 0, $exception);
        }
    }
}
