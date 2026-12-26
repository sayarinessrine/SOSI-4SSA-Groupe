<?php

namespace App\Controller;

use App\Service\WellnessApi;
use App\Service\WellnessApiException;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

final class PredictionController extends AbstractController
{
    #[Route('/historique', name: 'app_history', methods: ['GET'])]
    public function history(WellnessApi $api): Response
    {
        try {
            $predictions = $api->request('GET', '/predictions/mes');
        } catch (WellnessApiException $exception) {
            $this->addFlash('error', $exception->getMessage());
            $predictions = [];
        }

        return $this->render('prediction/history.html.twig', ['predictions' => $predictions]);
    }

    #[Route('/analyses/{id}', name: 'app_prediction_show', requirements: ['id' => '\\d+'], methods: ['GET'])]
    public function show(int $id, WellnessApi $api): Response
    {
        try {
            $prediction = $api->request('GET', '/predictions/'.$id);
        } catch (WellnessApiException $exception) {
            throw $this->createNotFoundException($exception->getMessage());
        }

        return $this->render('prediction/show.html.twig', ['prediction' => $prediction]);
    }
}
