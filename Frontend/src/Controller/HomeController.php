<?php

namespace App\Controller;

use App\Service\WellnessApi;
use App\Service\WellnessApiException;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class HomeController extends AbstractController
{
    #[Route('/', name: 'app_home', methods: ['GET'])]
    public function index(WellnessApi $api): Response
    {
        try {
            $predictions = $api->request('GET', '/predictions/mes');
            $evolution = $api->request('GET', '/predictions/mes/evolution');
            return $this->render('home/index.html.twig', [
                'predictions' => $predictions,
                'latest' => $predictions[0] ?? null,
                'evolution' => $evolution,
                'api_error' => null,
            ]);
        } catch (WellnessApiException $exception) {
            return $this->render('home/index.html.twig', [
                'predictions' => [], 'latest' => null, 'evolution' => null,
                'api_error' => $exception->getMessage(),
            ]);
        }
    }
}
